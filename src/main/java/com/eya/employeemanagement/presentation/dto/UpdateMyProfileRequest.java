package com.eya.employeemanagement.presentation.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UpdateMyProfileRequest {
    @NotBlank private String firstName;
    @NotBlank private String lastName;
    private String phone;
    private String jobTitle;
}
