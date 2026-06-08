package com.eya.employeemanagement.presentation.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class DepartmentRequest {
    @NotBlank private String name;
    private String description;
}
