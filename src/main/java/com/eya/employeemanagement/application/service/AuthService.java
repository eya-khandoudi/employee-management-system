package com.eya.employeemanagement.application.service;

import com.eya.employeemanagement.presentation.dto.AuthResponse;
import com.eya.employeemanagement.presentation.dto.LoginRequest;
import com.eya.employeemanagement.presentation.dto.MeResponse;
import com.eya.employeemanagement.presentation.dto.RegisterRequest;

public interface AuthService {

    AuthResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);

    MeResponse me(Long userId, String email, String role);
}
