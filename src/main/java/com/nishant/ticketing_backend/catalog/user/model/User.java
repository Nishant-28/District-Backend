package com.nishant.ticketing_backend.catalog.user.model;

import com.nishant.ticketing_backend.catalog.booking.model.Booking;
import com.nishant.ticketing_backend.catalog.common.enums.UserRole;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true)
    private String email;

    private String name;

    @Column(name = "workos_id", unique = true)
    private String workosId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private UserRole role = UserRole.USER;

    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @Column(name = "email_verified")
    @Builder.Default
    private Boolean emailVerified = false;

    @Column(name = "email_verification_id")
    private String emailVerificationId;

    @OneToMany(mappedBy = "userId")
    // @Builder.Default     // cascade = CascadeType.ALL, orphanRemoval = true
    // @ToString.Exclude
    // @EqualsAndHashCode.Exclude
    private List<Booking> bookings = new ArrayList<>();

    // @PrePersist
    // protected void onCreate() {
    //     if (createdAt == null) {
    //         createdAt = Instant.now();
    //     }
    //      if (role == null) role = UserRole.USER;
    // }
}
