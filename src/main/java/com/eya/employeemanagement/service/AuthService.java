package com.eya.employeemanagement.service;

import com.eya.employeemanagement.domain.AppUser;
import com.eya.employeemanagement.domain.Employee;
import com.eya.employeemanagement.domain.Role;
import com.eya.employeemanagement.dto.AuthResponse;
import com.eya.employeemanagement.dto.LoginRequest;
import com.eya.employeemanagement.dto.MeResponse;
import com.eya.employeemanagement.dto.RegisterRequest;
import com.eya.employeemanagement.repository.AppUserRepository;
import com.eya.employeemanagement.repository.EmployeeRepository;
import com.eya.employeemanagement.security.JwtService;
import com.eya.employeemanagement.util.EmployeeMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AppUserRepository appUserRepository;
    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    @Transactional
    public AuthResponse register(RegisterRequest r) {
        String email = r.getEmail().trim().toLowerCase();
        if (appUserRepository.existsByEmailIgnoreCase(email)) {
            throw new IllegalArgumentException("Email already registered");
        }
        AppUser user =
                AppUser.builder()
                        .email(email)
                        .password(passwordEncoder.encode(r.getPassword()))
                        .role(Role.EMPLOYEE)
                        .build();
        user = appUserRepository.save(user);
        Employee employee =
                Employee.builder()
                        .firstName(r.getFirstName().trim())
                        .lastName(r.getLastName().trim())
                        .workEmail(email)
                        .phone(r.getPhone())
                        .jobTitle(r.getJobTitle())
                        .user(user)
                        .build();
        employeeRepository.save(employee);
        String token = jwtService.generateToken(user.getId(), user.getEmail(), user.getRole());
        return new AuthResponse(token, user.getEmail(), user.getRole().name());
    }

    public AuthResponse login(LoginRequest r) {
        String email = r.getEmail().trim().toLowerCase();
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(email, r.getPassword()));
        AppUser user =
                appUserRepository
                        .findByEmailIgnoreCase(email)
                        .orElseThrow(() -> new IllegalArgumentException("Invalid credentials"));
        String token = jwtService.generateToken(user.getId(), user.getEmail(), user.getRole());
        return new AuthResponse(token, user.getEmail(), user.getRole().name());
    }

    @Transactional(readOnly = true)
    public MeResponse me(Long userId, String email, String role) {
        return employeeRepository
                .findByUser_Id(userId)
                .map(
                        e ->
                                MeResponse.builder()
                                        .email(email)
                                        .role(role)
                                        .employee(EmployeeMapper.toResponse(e))
                                        .build())
                .orElseGet(() -> MeResponse.builder().email(email).role(role).employee(null).build());
    }
}
