package com.eya.employeemanagement.presentation.web.controller;

import com.eya.employeemanagement.domain.enums.LeaveStatus;
import com.eya.employeemanagement.presentation.dto.LeaveResponse;
import com.eya.employeemanagement.presentation.dto.LeaveReviewRequest;
import com.eya.employeemanagement.application.service.LeaveService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/leaves")
@RequiredArgsConstructor
public class AdminLeaveController {

    private final LeaveService leaveService;

    @GetMapping
    public Page<LeaveResponse> list(@RequestParam(required = false) LeaveStatus status, Pageable pageable) {
        return leaveService.adminList(status, pageable);
    }

    @PatchMapping("/{id}/approve")
    public LeaveResponse approve(@PathVariable Long id, @RequestBody(required = false) LeaveReviewRequest request) {
        return leaveService.approve(id, request);
    }

    @PatchMapping("/{id}/reject")
    public LeaveResponse reject(@PathVariable Long id, @RequestBody(required = false) LeaveReviewRequest request) {
        return leaveService.reject(id, request);
    }
}
