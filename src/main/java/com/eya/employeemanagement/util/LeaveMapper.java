package com.eya.employeemanagement.util;

import com.eya.employeemanagement.domain.LeaveRequest;
import com.eya.employeemanagement.dto.LeaveResponse;

public final class LeaveMapper {

    private LeaveMapper() {}

    public static LeaveResponse toResponse(LeaveRequest r) {
        String name =
                r.getEmployee().getFirstName() + " " + r.getEmployee().getLastName();
        return LeaveResponse.builder()
                .id(r.getId())
                .employeeId(r.getEmployee().getId())
                .employeeName(name)
                .startDate(r.getStartDate())
                .endDate(r.getEndDate())
                .reason(r.getReason())
                .status(r.getStatus())
                .adminComment(r.getAdminComment())
                .createdAt(r.getCreatedAt())
                .reviewedAt(r.getReviewedAt())
                .build();
    }
}
