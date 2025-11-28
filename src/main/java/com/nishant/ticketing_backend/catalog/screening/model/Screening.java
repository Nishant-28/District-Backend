package com.nishant.ticketing_backend.catalog.screening.model;

import com.nishant.ticketing_backend.catalog.user.model.Auditorium;
import com.nishant.ticketing_backend.catalog.booking.model.Booking;
import com.nishant.ticketing_backend.catalog.show.model.Show;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "screenings")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Screening {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "show_id", nullable = false)
    private Show show;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "auditorium_id", nullable = false)
    private Auditorium auditorium;

    @Column(name = "starts_at", nullable = false)
    private Instant startsAt;

    @Column(name = "ends_at")
    private Instant endsAt;

    @Column(name = "external_show_code")
    private String externalShowCode;

    @Column(name = "is_deleted")
    @Builder.Default
    private Boolean isDeleted = true;

    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @OneToMany(mappedBy = "screening")
    private List<SeatInstance> seatInstances = new ArrayList<>();

    @OneToMany(mappedBy = "screeningId")
    private List<Booking> bookings = new ArrayList<>();
}
