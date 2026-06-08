package com.eya.employeemanagement.application.service.impl;

import com.eya.employeemanagement.domain.entity.Employee;
import com.eya.employeemanagement.domain.entity.LeaveRequest;
import com.eya.employeemanagement.domain.enums.LeaveStatus;
import com.eya.employeemanagement.presentation.dto.LeaveCreateRequest;
import com.eya.employeemanagement.presentation.dto.LeaveResponse;
import com.eya.employeemanagement.presentation.dto.LeaveReviewRequest;
import com.eya.employeemanagement.infrastructure.persistence.repository.EmployeeRepository;
import com.eya.employeemanagement.infrastructure.persistence.repository.LeaveRequestRepository;
import com.eya.employeemanagement.infrastructure.security.AppUserDetails;
import com.eya.employeemanagement.presentation.mapper.LeaveMapper;
import com.eya.employeemanagement.infrastructure.security.SecurityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import com.eya.employeemanagement.application.service.LeaveService;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LeaveServiceImpl implements LeaveService {

    private final LeaveRequestRepository leaveRequestRepository;
    private final EmployeeRepository employeeRepository;

    @Transactional
    public LeaveResponse create(LeaveCreateRequest req) {
        AppUserDetails u = SecurityUtil.currentUser();
        Employee e =
                employeeRepository
                        .findByUser_Id(u.getId())
                        .orElseThrow(
                                () ->
                                        new ResponseStatusException(
                                                HttpStatus.BAD_REQUEST,
                                                "Only employees with a linked profile can request leave"));
        if (req.getEndDate().isBefore(req.getStartDate())) {
            throw new IllegalArgumentException("End date must be on or after start date");
        }
        LeaveRequest lr =
                LeaveRequest.builder()
                        .employee(e)
                        .startDate(req.getStartDate())
                        .endDate(req.getEndDate())
                        .reason(req.getReason())
                        .status(LeaveStatus.PENDING)
                        .createdAt(Instant.now())
                        .build();
        lr = leaveRequestRepository.save(lr);
        return LeaveMapper.toResponse(lr);
    }

    @Transactional(readOnly = true)
    public List<LeaveResponse> myLeaves() {
        AppUserDetails u = SecurityUtil.currentUser();
        Employee e =
                employeeRepository
                        .findByUser_Id(u.getId())
                        .orElseThrow(
                                () ->
                                        new ResponseStatusException(
                                                HttpStatus.NOT_FOUND, "No employee profile linked to this account"));
        return leaveRequestRepository.findByEmployeeIdOrderByCreatedAtDesc(e.getId()).stream()
                .map(LeaveMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public Page<LeaveResponse> adminList(LeaveStatus status, Pageable pageable) {
        Page<LeaveRequest> page =
                status == null
                        ? leaveRequestRepository.findAllByOrderByCreatedAtDesc(pageable)
                        : leaveRequestRepository.findByStatus(status, pageable);
        return page.map(LeaveMapper::toResponse);
    }

    @Transactional
    public LeaveResponse approve(Long id, LeaveReviewRequest req) {
        LeaveRequest lr = find(id);
        if (lr.getStatus() != LeaveStatus.PENDING) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Leave is not pending");
        }
        lr.setStatus(LeaveStatus.APPROVED);
        lr.setAdminComment(req != null ? req.getComment() : null);
        lr.setReviewedAt(Instant.now());
        return LeaveMapper.toResponse(leaveRequestRepository.save(lr));
    }

    @Transactional
    public LeaveResponse reject(Long id, LeaveReviewRequest req) {
        LeaveRequest lr = find(id);
        if (lr.getStatus() != LeaveStatus.PENDING) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Leave is not pending");
        }
        lr.setStatus(LeaveStatus.REJECTED);
        lr.setAdminComment(req != null ? req.getComment() : null);
        lr.setReviewedAt(Instant.now());
        return LeaveMapper.toResponse(leaveRequestRepository.save(lr));
    }

    private LeaveRequest find(Long id) {
        return leaveRequestRepository
                .findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Leave request not found"));
    }
}
