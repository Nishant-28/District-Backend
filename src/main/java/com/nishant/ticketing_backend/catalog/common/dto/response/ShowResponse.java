package com.nishant.ticketing_backend.catalog.common.dto.response;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ShowResponse {
    private UUID id;
    private String title;
    private String description;
    private Integer durationMinutes;
    private String language;
    private String genre;
    private LocalDate releaseDate;
    private String rating;
    private String posterUrl;
    private String trailerUrl;
    private String isDeleted;
    private Instant createdAt;
    private Instant updatedAt;
    private Instant totalScreenings; //count fo active screenings
}
