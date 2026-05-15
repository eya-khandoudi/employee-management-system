package com.eya.employeemanagement.controller;

import com.eya.employeemanagement.dto.AuthResponse;
import com.eya.employeemanagement.dto.LoginRequest;
import com.eya.employeemanagement.dto.RegisterRequest;
import com.eya.employeemanagement.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public AuthResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }
}
