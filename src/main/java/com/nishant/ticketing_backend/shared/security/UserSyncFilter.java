package com.nishant.ticketing_backend.shared.security;

import com.nishant.ticketing_backend.catalog.common.enums.UserRole;
import com.nishant.ticketing_backend.catalog.user.model.User;
import com.nishant.ticketing_backend.catalog.user.repository.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Instant;
import java.util.List;

@Component
@RequiredArgsConstructor
public class UserSyncFilter extends OncePerRequestFilter {

    private final UserRepository userRepository;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth instanceof JwtAuthenticationToken jwtAuth) {
            String workosId = jwtAuth.getToken().getSubject(); // 'sub' claim
            String email = (String) jwtAuth.getToken().getClaims().get("email");
            String name = (String) jwtAuth.getToken().getClaims().get("name");
            Boolean emailVerified = (Boolean) jwtAuth.getToken().getClaims().get("email_verified");

            // Sync with DB
            User user = userRepository.findByWorkosId(workosId)
                    .orElseGet(() -> {
                        User newUser = User.builder()
                                .workosId(workosId)
                                .email(email)
                                .name(name != null ? name : "")
                                .role(UserRole.USER) // Default role
                                .emailVerified(emailVerified != null ? emailVerified : false)
                                .createdAt(Instant.now())
                                .build();
                        return userRepository.save(newUser);
                    });

            // Update email verification status from JWT if it has changed
            if (emailVerified != null && !emailVerified.equals(user.getEmailVerified())) {
                user.setEmailVerified(emailVerified);
                user = userRepository.save(user);
            }

            // Create custom Authentication with User ID and Roles
            List<SimpleGrantedAuthority> authorities = List
                    .of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()));

            UsernamePasswordAuthenticationToken newAuth = new UsernamePasswordAuthenticationToken(
                    user, // Principal is the User entity
                    jwtAuth.getToken(), // Credentials (the JWT)
                    authorities);

            SecurityContextHolder.getContext().setAuthentication(newAuth);
        }

        chain.doFilter(request, response);
    }
}
