package com.eya.employeemanagement.application.service;

import com.eya.employeemanagement.domain.enums.LeaveStatus;
import com.eya.employeemanagement.presentation.dto.LeaveCreateRequest;
import com.eya.employeemanagement.presentation.dto.LeaveResponse;
import com.eya.employeemanagement.presentation.dto.LeaveReviewRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface LeaveService {

    LeaveResponse create(LeaveCreateRequest request);

    List<LeaveResponse> myLeaves();

    Page<LeaveResponse> adminList(LeaveStatus status, Pageable pageable);

    LeaveResponse approve(Long id, LeaveReviewRequest request);

    LeaveResponse reject(Long id, LeaveReviewRequest request);
}
