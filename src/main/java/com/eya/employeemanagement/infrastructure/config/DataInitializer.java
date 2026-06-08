package com.eya.employeemanagement.infrastructure.config;

import com.eya.employeemanagement.domain.entity.AppUser;
import com.eya.employeemanagement.domain.enums.Role;
import com.eya.employeemanagement.infrastructure.persistence.repository.AppUserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class DataInitializer {

    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;

    @Bean
    CommandLineRunner seedAdmin() {
        return args -> {
            String email = "admin@admin.com";
            if (appUserRepository.existsByEmailIgnoreCase(email)) {
                return;
            }
            AppUser admin =
                    AppUser.builder()
                            .email(email)
                            .password(passwordEncoder.encode("admin123"))
                            .role(Role.ADMIN)
                            .build();
            appUserRepository.save(admin);
            log.info("Seeded admin user: {} / admin123", email);
        };
    }
}
