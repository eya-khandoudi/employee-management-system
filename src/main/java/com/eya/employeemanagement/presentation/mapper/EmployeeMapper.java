package com.eya.employeemanagement.presentation.mapper;

import com.eya.employeemanagement.domain.entity.Employee;
import com.eya.employeemanagement.presentation.dto.EmployeeResponse;

public final class EmployeeMapper {

    private EmployeeMapper() {}

    public static EmployeeResponse toResponse(Employee e) {
        if (e == null) {
            return null;
        }
        Long deptId = e.getDepartment() != null ? e.getDepartment().getId() : null;
        String deptName = e.getDepartment() != null ? e.getDepartment().getName() : null;
        Long userId = e.getUser() != null ? e.getUser().getId() : null;
        String pic = null;
        if (e.getProfileImagePath() != null && !e.getProfileImagePath().isBlank()) {
            pic = "/uploads/" + e.getProfileImagePath().replace("\\", "/");
        }
        return EmployeeResponse.builder()
                .id(e.getId())
                .firstName(e.getFirstName())
                .lastName(e.getLastName())
                .workEmail(e.getWorkEmail())
                .phone(e.getPhone())
                .jobTitle(e.getJobTitle())
                .hireDate(e.getHireDate())
                .departmentId(deptId)
                .departmentName(deptName)
                .userId(userId)
                .profileImageUrl(pic)
                .build();
    }
}
