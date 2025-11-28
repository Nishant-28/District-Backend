package com.nishant.ticketing_backend.catalog.user.model;

import com.nishant.ticketing_backend.catalog.venue.model.Venue;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "auditoriums")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Auditorium {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "venue_id", nullable = false)
    private Venue venue;

    private String name;

    private Integer capacity;

    @OneToMany(mappedBy = "auditorium")
    private List<Seat> seats = new ArrayList<>();
}
