package com.eya.employeemanagement.application.service;

import com.eya.employeemanagement.presentation.dto.DepartmentRequest;
import com.eya.employeemanagement.presentation.dto.DepartmentResponse;

import java.util.List;

public interface DepartmentService {

    List<DepartmentResponse> listAll();

    DepartmentResponse get(Long id);

    DepartmentResponse create(DepartmentRequest request);

    DepartmentResponse update(Long id, DepartmentRequest request);

    void delete(Long id);
}
