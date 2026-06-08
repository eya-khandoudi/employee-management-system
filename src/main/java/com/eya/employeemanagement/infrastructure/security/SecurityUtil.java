package com.eya.employeemanagement.infrastructure.security;

import com.eya.employeemanagement.infrastructure.security.AppUserDetails;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.server.ResponseStatusException;

import static org.springframework.http.HttpStatus.UNAUTHORIZED;

public final class SecurityUtil {

    private SecurityUtil() {}

    public static AppUserDetails currentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof AppUserDetails user)) {
            throw new ResponseStatusException(UNAUTHORIZED, "Not authenticated");
        }
        return user;
    }
}
