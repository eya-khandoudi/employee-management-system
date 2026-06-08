package com.eya.employeemanagement.presentation.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeResponse {
    private Long id;
    private String firstName;
    private String lastName;
    private String workEmail;
    private String phone;
    private String jobTitle;
    private LocalDate hireDate;
    private Long departmentId;
    private String departmentName;
    private Long userId;
    private String profileImageUrl;
}
