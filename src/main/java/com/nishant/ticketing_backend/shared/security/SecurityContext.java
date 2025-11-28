package com.nishant.ticketing_backend.shared.security;

import com.nishant.ticketing_backend.catalog.common.enums.UserRole;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

/**
 * Holds authenticated user information for the current request
 * This is stored in ThreadLocal, meaning each HTTP request thread has its own copy
 * (NOT Written by Me)
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SecurityContext {
    private UUID userId;
    private String email;
    private String workosId;
    private String name;
    private UserRole role;

    public boolean isAuthenticated() {
        return userId != null;
    }

    public boolean isAdmin() {
        return hasRole(UserRole.ADMIN);
    }

    public boolean isUser() {
        return hasRole(UserRole.USER);
    }

    boolean hasRole(UserRole userRole) {
        return role != null && role.equals(userRole);
    }
}