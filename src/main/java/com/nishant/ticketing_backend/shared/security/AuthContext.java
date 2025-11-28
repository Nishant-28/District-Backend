package com.nishant.ticketing_backend.shared.security;

import com.nishant.ticketing_backend.catalog.common.enums.UserRole;
import com.nishant.ticketing_backend.catalog.user.model.User;
import org.springframework.security.core.Authentication;

import java.util.UUID;

/**
 * Manages the SecurityContext using Spring Security
 * Adapted to maintain backward compatibility with the previous custom
 * implementation
 */
public class AuthContext {

    /**
     * Get security context for current request thread
     */
    public static SecurityContext getContext() {
        User user = getCurrentUser();
        if (user != null) {
            return new SecurityContext(
                    user.getId(),
                    user.getEmail(),
                    user.getWorkosId(),
                    user.getName(),
                    user.getRole());
        }
        return new SecurityContext();
    }

    /**
     * Clear security context
     */
    public static void clear() {
        org.springframework.security.core.context.SecurityContextHolder.clearContext();
    }

    /**
     * Convenience method to get current user ID
     */
    public static UUID getCurrentUserId() {
        User user = getCurrentUser();
        return user != null ? user.getId() : null;
    }

    /**
     * Check if user is authenticated
     */
    public static boolean isAuthenticated() {
        return getCurrentUser() != null;
    }

    public static boolean hasRole(UserRole role) {
        User user = getCurrentUser();
        return user != null && user.getRole() == role;
    }

    public static boolean isAdmin() {
        return hasRole(UserRole.ADMIN);
    }

    public static UserRole getCurrentUserRole() {
        User user = getCurrentUser();
        return user != null ? user.getRole() : null;
    }

    private static User getCurrentUser() {
        Authentication auth = org.springframework.security.core.context.SecurityContextHolder.getContext()
                .getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof User) {
            return (User) auth.getPrincipal();
        }
        return null;
    }
}