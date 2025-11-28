package com.nishant.ticketing_backend.catalog.user.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "cities")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class City {
    @Id
    private int id;

    @Column(nullable = false, unique = true)
    private String name;

    private boolean isDeleted;
}
