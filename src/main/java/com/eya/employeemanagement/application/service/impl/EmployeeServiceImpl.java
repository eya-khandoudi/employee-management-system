package com.eya.employeemanagement.application.service.impl;

import com.eya.employeemanagement.domain.entity.AppUser;
import com.eya.employeemanagement.domain.entity.Department;
import com.eya.employeemanagement.domain.entity.Employee;
import com.eya.employeemanagement.domain.enums.Role;
import com.eya.employeemanagement.presentation.dto.EmployeeRequest;
import com.eya.employeemanagement.presentation.dto.EmployeeResponse;
import com.eya.employeemanagement.presentation.dto.UpdateMyProfileRequest;
import com.eya.employeemanagement.infrastructure.persistence.repository.AppUserRepository;
import com.eya.employeemanagement.infrastructure.persistence.repository.DepartmentRepository;
import com.eya.employeemanagement.infrastructure.persistence.repository.EmployeeRepository;
import com.eya.employeemanagement.infrastructure.security.AppUserDetails;
import com.eya.employeemanagement.presentation.mapper.EmployeeMapper;
import com.eya.employeemanagement.infrastructure.security.SecurityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import com.eya.employeemanagement.application.port.out.FileStoragePort;
import com.eya.employeemanagement.application.service.EmployeeService;
import java.io.IOException;

@Service
@RequiredArgsConstructor
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;
    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final FileStoragePort fileStoragePort;

    @Transactional(readOnly = true)
    public Page<EmployeeResponse> search(String q, Long departmentId, Pageable pageable) {
        String query = (q == null || q.isBlank()) ? null : q.trim();
        return employeeRepository
                .search(query, departmentId, pageable)
                .map(EmployeeMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public EmployeeResponse get(Long id) {
        return EmployeeMapper.toResponse(findEmployee(id));
    }

    @Transactional
    public EmployeeResponse create(EmployeeRequest req) {
        Employee e = new Employee();
        applyRequest(e, req);
        boolean hasAccEmail =
                req.getAccountEmail() != null && !req.getAccountEmail().isBlank();
        boolean hasAccPwd =
                req.getAccountPassword() != null && !req.getAccountPassword().isBlank();
        if (hasAccEmail != hasAccPwd) {
            throw new IllegalArgumentException(
                    "Account email and password must both be provided, or both omitted");
        }
        boolean wantsAccount = hasAccEmail;
        if (wantsAccount) {
            String accEmail = req.getAccountEmail().trim().toLowerCase();
            if (appUserRepository.existsByEmailIgnoreCase(accEmail)) {
                throw new IllegalArgumentException("Account email already in use");
            }
            if (req.getAccountPassword().length() < 6) {
                throw new IllegalArgumentException("Account password must be at least 6 characters");
            }
            AppUser user =
                    AppUser.builder()
                            .email(accEmail)
                            .password(passwordEncoder.encode(req.getAccountPassword()))
                            .role(Role.EMPLOYEE)
                            .build();
            user = appUserRepository.save(user);
            e.setUser(user);
            if (e.getWorkEmail() == null || e.getWorkEmail().isBlank()) {
                e.setWorkEmail(accEmail);
            }
        }
        e = employeeRepository.save(e);
        return EmployeeMapper.toResponse(e);
    }

    @Transactional
    public EmployeeResponse update(Long id, EmployeeRequest req) {
        Employee e = findEmployee(id);
        applyRequest(e, req);
        return EmployeeMapper.toResponse(employeeRepository.save(e));
    }

    @Transactional
    public void delete(Long id) {
        Employee e = findEmployee(id);
        AppUser user = e.getUser();
        employeeRepository.delete(e);
        if (user != null) {
            appUserRepository.delete(user);
        }
    }

    @Transactional
    public EmployeeResponse uploadProfilePictureAdmin(Long employeeId, MultipartFile file)
            throws IOException {
        Employee e = findEmployee(employeeId);
        e.setProfileImagePath(fileStoragePort.storeProfilePicture(file));
        return EmployeeMapper.toResponse(employeeRepository.save(e));
    }

    private Employee findEmployee(Long id) {
        return employeeRepository
                .findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Employee not found"));
    }

    private void applyRequest(Employee e, EmployeeRequest req) {
        e.setFirstName(req.getFirstName().trim());
        e.setLastName(req.getLastName().trim());
        e.setWorkEmail(req.getWorkEmail() != null ? req.getWorkEmail().trim() : null);
        e.setPhone(req.getPhone());
        e.setJobTitle(req.getJobTitle());
        e.setHireDate(req.getHireDate());
        if (req.getDepartmentId() == null) {
            e.setDepartment(null);
        } else {
            Department d =
                    departmentRepository
                            .findById(req.getDepartmentId())
                            .orElseThrow(
                                    () ->
                                            new ResponseStatusException(
                                                    HttpStatus.BAD_REQUEST, "Department not found"));
            e.setDepartment(d);
        }
    }

    @Transactional(readOnly = true)
    public EmployeeResponse myProfile() {
        AppUserDetails u = SecurityUtil.currentUser();
        Employee e =
                employeeRepository
                        .findByUser_Id(u.getId())
                        .orElseThrow(
                                () ->
                                        new ResponseStatusException(
                                                HttpStatus.NOT_FOUND, "No employee profile linked to this account"));
        return EmployeeMapper.toResponse(e);
    }

    @Transactional
    public EmployeeResponse updateMyProfile(UpdateMyProfileRequest req) {
        AppUserDetails u = SecurityUtil.currentUser();
        Employee e =
                employeeRepository
                        .findByUser_Id(u.getId())
                        .orElseThrow(
                                () ->
                                        new ResponseStatusException(
                                                HttpStatus.NOT_FOUND, "No employee profile linked to this account"));
        e.setFirstName(req.getFirstName().trim());
        e.setLastName(req.getLastName().trim());
        e.setPhone(req.getPhone());
        e.setJobTitle(req.getJobTitle());
        return EmployeeMapper.toResponse(employeeRepository.save(e));
    }

    @Transactional
    public EmployeeResponse uploadMyProfilePicture(MultipartFile file) throws IOException {
        AppUserDetails u = SecurityUtil.currentUser();
        Employee e =
                employeeRepository
                        .findByUser_Id(u.getId())
                        .orElseThrow(
                                () ->
                                        new ResponseStatusException(
                                                HttpStatus.NOT_FOUND, "No employee profile linked to this account"));
        e.setProfileImagePath(fileStoragePort.storeProfilePicture(file));
        return EmployeeMapper.toResponse(employeeRepository.save(e));
    }
}
