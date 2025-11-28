package com.nishant.ticketing_backend.catalog.venue.model;

import com.nishant.ticketing_backend.catalog.user.model.Auditorium;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "venues")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Venue {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String name;

    // @Column(columnDefinition = "TEXT")
    // private String address;

    private String city;

    private String state;

    private String country;

    private Integer pincode;

    @OneToMany(mappedBy = "venue")
    private List<Auditorium> auditoriums = new ArrayList<>();
}
