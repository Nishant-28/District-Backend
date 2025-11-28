package com.nishant.ticketing_backend.catalog.user.model;

import com.nishant.ticketing_backend.catalog.common.enums.SeatType;
import com.nishant.ticketing_backend.catalog.screening.model.SeatInstance;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "seats")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Seat {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "auditorium_id", nullable = false)
    private Auditorium auditorium;

    @Column(name = "row_label", length = 10)
    private String rowLabel;

    @Column(name = "seat_number")
    private Integer seatNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "seat_type", length = 20)
    private SeatType seatType;

    @OneToMany(mappedBy = "seat")
    private List<SeatInstance> seatInstances = new ArrayList<>();
}
