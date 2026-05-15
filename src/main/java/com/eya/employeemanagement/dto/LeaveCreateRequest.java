package com.eya.employeemanagement.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;

@Data
public class LeaveCreateRequest {
    @NotNull private LocalDate startDate;
    @NotNull private LocalDate endDate;
    private String reason;
}
