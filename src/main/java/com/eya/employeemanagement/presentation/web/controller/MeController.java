package com.eya.employeemanagement.presentation.web.controller;

import com.eya.employeemanagement.presentation.dto.*;
import com.eya.employeemanagement.application.service.AuthService;
import com.eya.employeemanagement.application.service.EmployeeService;
import com.eya.employeemanagement.application.service.LeaveService;
import com.eya.employeemanagement.infrastructure.security.SecurityUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/me")
@RequiredArgsConstructor
public class MeController {

    private final AuthService authService;
    private final EmployeeService employeeService;
    private final LeaveService leaveService;

    @GetMapping
    public MeResponse me() {
        var u = SecurityUtil.currentUser();
        return authService.me(u.getId(), u.getEmail(), u.getRole().name());
    }

    @GetMapping("/profile")
    public EmployeeResponse myProfile() {
        return employeeService.myProfile();
    }

    @PutMapping("/profile")
    public EmployeeResponse updateMyProfile(@Valid @RequestBody UpdateMyProfileRequest request) {
        return employeeService.updateMyProfile(request);
    }

    @PostMapping(value = "/profile-picture", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public EmployeeResponse uploadMyPicture(@RequestParam("file") MultipartFile file) throws IOException {
        return employeeService.uploadMyProfilePicture(file);
    }

    @GetMapping("/leaves")
    public List<LeaveResponse> myLeaves() {
        return leaveService.myLeaves();
    }

    @PostMapping("/leaves")
    public LeaveResponse requestLeave(@Valid @RequestBody LeaveCreateRequest request) {
        return leaveService.create(request);
    }
}
