package com.nishant.ticketing_backend.catalog.user.service;

import com.nishant.ticketing_backend.catalog.common.enums.UserRole;
import com.nishant.ticketing_backend.catalog.user.model.User;
import com.nishant.ticketing_backend.catalog.user.repository.UserRepository;
import com.workos.WorkOS;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailVerificationService {

    private final WorkOS workOS;
    private final UserRepository userRepository;
    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${workos.api-key}")
    private String workosApiKey;

    /**
     * Sends a verification code to the user's email using WorkOS Magic Auth
     * @param email The user's email address
     * @return Response containing the verification code ID
     */
    public Map<String, Object> sendVerificationCode(String email) {
        try {
            log.info("Sending verification code to email: {}", email);

            // Use WorkOS Magic Auth API to send a code to the email
            String url = "https://api.workos.com/user_management/magic_auth/send";

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(workosApiKey);

            Map<String, String> requestBody = new HashMap<>();
            requestBody.put("email", email);

            HttpEntity<Map<String, String>> request = new HttpEntity<>(requestBody, headers);

            ResponseEntity<Map> response = restTemplate.postForEntity(url, request, Map.class);

            if (response.getStatusCode() == HttpStatus.CREATED && response.getBody() != null) {
                log.info("Verification code sent successfully to: {}", email);
                return response.getBody();
            } else {
                throw new RuntimeException("Failed to send verification code");
            }

        } catch (Exception e) {
            log.error("Failed to send verification code to email: {}", email, e);
            throw new RuntimeException("Failed to send verification code: " + e.getMessage());
        }
    }

    /**
     * Syncs a user from WorkOS to our local database
     * @param workosUser The WorkOS user object
     * @return The local User entity
     */
    @Transactional
    public User syncUserFromWorkOS(com.workos.usermanagement.models.User workosUser) {
        try {
            log.info("Syncing user from WorkOS: {}", workosUser.getId());

            User user = userRepository.findByWorkosId(workosUser.getId())
                    .orElseGet(() -> {
                        User newUser = User.builder()
                                .workosId(workosUser.getId())
                                .email(workosUser.getEmail())
                                .name(workosUser.getFirstName() != null ? workosUser.getFirstName() : "")
                                .role(UserRole.USER)
                                .emailVerified(workosUser.getEmailVerified())
                                .createdAt(Instant.now())
                                .build();
                        return userRepository.save(newUser);
                    });

            // Update email verification status if it has changed
            if (workosUser.getEmailVerified() != user.getEmailVerified()) {
                user.setEmailVerified(workosUser.getEmailVerified());
                user = userRepository.save(user);
                log.info("Updated email verification status for user: {}", workosUser.getId());
            }

            return user;

        } catch (Exception e) {
            log.error("Failed to sync user from WorkOS: {}", workosUser.getId(), e);
            throw new RuntimeException("Failed to sync user: " + e.getMessage());
        }
    }

    /**
     * Gets the user from WorkOS to check current email verification status
     * @param userId The WorkOS user ID
     * @return The WorkOS User object
     */
    public com.workos.usermanagement.models.User getUserFromWorkOS(String userId) {
        try {
            log.info("Getting user from WorkOS: {}", userId);
            return workOS.userManagement.getUser(userId);
        } catch (Exception e) {
            log.error("Failed to get user from WorkOS: {}", userId, e);
            throw new RuntimeException("Failed to get user from WorkOS: " + e.getMessage());
        }
    }

    /**
     * Checks if a user's email is verified (from local database)
     * @param workosId The WorkOS user ID
     * @return true if email is verified, false otherwise
     */
    public boolean isEmailVerified(String workosId) {
        return userRepository.findByWorkosId(workosId)
                .map(User::getEmailVerified)
                .orElse(false);
    }

    /**
     * Checks email verification status from WorkOS and syncs to local database
     * @param workosId The WorkOS user ID
     * @return true if email is verified, false otherwise
     */
    @Transactional
    public boolean checkAndSyncEmailVerification(String workosId) {
        try {


            // Get user from WorkOS and add update local DB
            com.workos.usermanagement.models.User workosUser = getUserFromWorkOS(workosId);
            syncUserFromWorkOS(workosUser);
            User localUser = userRepository.findByWorkosId(workosId)
                    .orElseThrow(() -> new RuntimeException("User not found in local database: " + workosId));

            // Update local status if different
            if (workosUser.getEmailVerified() != localUser.getEmailVerified()) {
                localUser.setEmailVerified(workosUser.getEmailVerified());
                userRepository.save(localUser);
                log.info("Synced email verification status for user: {}. Verified: {}",
                        workosId, workosUser.getEmailVerified());
            }

            return workosUser.getEmailVerified();

        } catch (Exception e) {
            log.error("Failed to check and sync email verification for user: {}", workosId, e);
            throw new RuntimeException("Failed to check email verification: " + e.getMessage());
        }
    }

    /**
     * Marks a user's email as verified in local database (used when syncing with WorkOS)
     * @param workosId The WorkOS user ID
     */
    @Transactional
    public void markEmailAsVerified(String workosId) {
        userRepository.findByWorkosId(workosId).ifPresent(user -> {
            user.setEmailVerified(true);
            user.setEmailVerificationId(null);
            userRepository.save(user);
            log.info("Marked email as verified for user: {}", workosId);
        });
    }
}
