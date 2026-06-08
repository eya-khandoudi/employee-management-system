package com.eya.employeemanagement.presentation.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.time.LocalDate;

@Data
public class EmployeeRequest {
    @NotBlank private String firstName;
    @NotBlank private String lastName;
    private String workEmail;
    private String phone;
    private String jobTitle;
    private LocalDate hireDate;
    private Long departmentId;

    /** If both set, an EMPLOYEE login is created and linked. */
    private String accountEmail;

    private String accountPassword;
}
