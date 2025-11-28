package com.nishant.ticketing_backend.catalog.user.controller;

import com.nishant.ticketing_backend.catalog.common.dto.request.*;
import com.nishant.ticketing_backend.catalog.common.dto.response.AuthResponse;
import com.nishant.ticketing_backend.catalog.user.service.EmailVerificationService;
import com.workos.WorkOS;
import com.workos.usermanagement.builders.AuthenticationAdditionalOptionsBuilder;
import com.workos.usermanagement.builders.CreateUserOptionsBuilder;
import com.workos.usermanagement.models.User;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.*;
import com.workos.usermanagement.models.Authentication;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:3001"}, allowedHeaders = "*", allowCredentials = "true")
@Tag(name = "Authentication", description = "User authentication endpoints")
public class AuthController {

    private final WorkOS workOS;
    private final EmailVerificationService emailVerificationService;

    @Value("${workos.client-id}")
    private String clientId;

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest request) {
        try {
            Authentication authResponse = workOS.userManagement.authenticateWithPassword(
                                                                clientId,
                                                                request.getEmail(),
                                                                request.getPassword(),
                                                                new AuthenticationAdditionalOptionsBuilder().build());

            String accessToken = authResponse.getAccessToken();

            assert authResponse.getUser() != null;
            AuthResponse response = new AuthResponse(
                    accessToken,
                    authResponse.getUser().getId(),
                    authResponse.getUser().getEmail(),
                    authResponse.getUser().getFirstName());

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(401).body(new AuthResponse(null, null, null, null));
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<Map<String, String>> logout() {
        Map<String, String> response = new HashMap<>();
        response.put("message", "Successfully logged out");
        return ResponseEntity.ok(response);
    }

    @PostMapping("/register")
    @Operation(summary = "Register a new user", description = "Creates a new user and sends email verification")
    public ResponseEntity<Map<String, Object>> register(@Valid @RequestBody RegisterRequest registerRequest) {
        try {
            log.info("Registering new user: {}", registerRequest.getEmail());

            var userOptionsBuilder = new CreateUserOptionsBuilder(registerRequest.getEmail())
                    .password(registerRequest.getPassword())
                    .firstName(registerRequest.getFirstName())
                    .emailVerified(true);

            if (registerRequest.getLastName() != null) userOptionsBuilder.lastName(registerRequest.getLastName());

            User createdUser = workOS.userManagement.createUser(userOptionsBuilder.build());
            emailVerificationService.syncUserFromWorkOS(createdUser);

//            // Send verification code to user's email using WorkOS Magic Auth
//            try {
//                Map<String, Object> verificationResponse = emailVerificationService.sendVerificationCode(createdUser.getEmail());
//                log.info("Verification code sent to user: {}", createdUser.getId());

                Map<String, Object> response = new HashMap<>();
                response.put("userId", createdUser.getId());
                response.put("email", createdUser.getEmail());
                response.put("firstName", createdUser.getFirstName());
                response.put("emailVerified", false);
                response.put("message", "Registration successful.");
//                response.put("verificationCodeId", verificationResponse.get("id"));
            response.put("verificationCodeId", 11111);
                log.info("User registered successfully with verification code: {}", createdUser.getId());
                return ResponseEntity.status(HttpStatus.CREATED).body(response);

//            } catch (Exception emailError) {
//                log.warn("Failed to send verification email, but user was created: {}", emailError.getMessage());
//
//                Map<String, Object> response = new HashMap<>();
//                response.put("userId", createdUser.getId());
//                response.put("email", createdUser.getEmail());
//                response.put("firstName", createdUser.getFirstName());
//                response.put("emailVerified", false);
//                response.put("message", "Registration successful. However, verification email could not be sent. Please request a new verification code.");
//
//                return ResponseEntity.status(HttpStatus.CREATED).body(response);
//            }

        } catch (Exception e) {
            log.error("User registration failed", e);
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "Registration failed: " + e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    @PostMapping("/resend-verification-code/{email}")
    @Operation(summary = "Resend verification code", description = "Resends verification code to user's email")
    public ResponseEntity<Map<String, Object>> resendVerificationCode(@PathVariable String email) {
        try {
            log.info("Resending verification code to: {}", email);

            Map<String, Object> verificationResponse = emailVerificationService.sendVerificationCode(email);

            Map<String, Object> response = new HashMap<>();
            response.put("message", "Verification code sent successfully");
            response.put("email", email);
            response.put("verificationCodeId", verificationResponse.get("id"));

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Failed to resend verification code to: {}", email, e);
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "Failed to send verification code: " + e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    @GetMapping("/check-verification/{userId}")
    @Operation(summary = "Check email verification status", description = "Checks if a user's email is verified")
    public ResponseEntity<Map<String, Object>> checkEmailVerification(@PathVariable String userId) {
        try {
            log.info("Checking email verification for user: {}", userId);
            boolean isVerified = emailVerificationService.checkAndSyncEmailVerification(userId);

            Map<String, Object> response = new HashMap<>();
            response.put("userId", userId);
            response.put("emailVerified", isVerified);
            response.put("message", isVerified ? "Email is verified" : "Email is not verified");

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Failed to check email verification for user: {}", userId, e);
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "Failed to check email verification: " + e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    @PostMapping("/verify-email")
    @Operation(summary = "Check email verification status", description = "")
    public boolean verifyEmail(@RequestBody VerifyEmailRequest verifyEmailRequest) {
        emailVerificationService.markEmailAsVerified(verifyEmailRequest.getUserId());
        return true;
    }
}
