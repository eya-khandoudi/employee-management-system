package com.eya.employeemanagement.infrastructure.persistence.repository;

import com.eya.employeemanagement.domain.entity.LeaveRequest;
import com.eya.employeemanagement.domain.enums.LeaveStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LeaveRequestRepository extends JpaRepository<LeaveRequest, Long> {

    Page<LeaveRequest> findByStatus(LeaveStatus status, Pageable pageable);

    Page<LeaveRequest> findAllByOrderByCreatedAtDesc(Pageable pageable);

    List<LeaveRequest> findByEmployeeIdOrderByCreatedAtDesc(Long employeeId);

    long countByStatus(LeaveStatus status);

    long countByEmployee_Department_Id(Long departmentId);

    long countByStatusAndReviewedAtBetween(LeaveStatus status, java.time.Instant start, java.time.Instant end);
}
