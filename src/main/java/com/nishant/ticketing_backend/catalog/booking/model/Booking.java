package com.nishant.ticketing_backend.catalog.booking.model;

import com.nishant.ticketing_backend.catalog.common.enums.BookingStatus;
import com.nishant.ticketing_backend.catalog.payment.model.Payment;
import com.nishant.ticketing_backend.catalog.screening.model.SeatInstance;
import com.nishant.ticketing_backend.catalog.screening.model.Screening;
import com.nishant.ticketing_backend.catalog.user.model.User;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "bookings")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Booking {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User userId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "screening_id", nullable = false)
    private Screening screeningId;

    @OneToMany(mappedBy = "booking")
    private List<SeatInstance> seatInstances = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @Column(length = 20, nullable = false)
    private BookingStatus status;

    @Column(name = "total_amount", precision = 10, scale = 2)
    private BigDecimal totalAmount;

    @OneToOne(mappedBy = "booking", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Payment payment;

    @Column(name = "created_at", updatable = false)
    private Instant createdAt = Instant.now();

    @Version
    private Long version;
}
