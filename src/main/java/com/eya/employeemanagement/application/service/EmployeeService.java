package com.eya.employeemanagement.application.service;

import com.eya.employeemanagement.presentation.dto.EmployeeRequest;
import com.eya.employeemanagement.presentation.dto.EmployeeResponse;
import com.eya.employeemanagement.presentation.dto.UpdateMyProfileRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

public interface EmployeeService {

    Page<EmployeeResponse> search(String q, Long departmentId, Pageable pageable);

    EmployeeResponse get(Long id);

    EmployeeResponse create(EmployeeRequest request);

    EmployeeResponse update(Long id, EmployeeRequest request);

    void delete(Long id);

    EmployeeResponse uploadProfilePictureAdmin(Long employeeId, MultipartFile file) throws IOException;

    EmployeeResponse myProfile();

    EmployeeResponse updateMyProfile(UpdateMyProfileRequest request);

    EmployeeResponse uploadMyProfilePicture(MultipartFile file) throws IOException;
}
