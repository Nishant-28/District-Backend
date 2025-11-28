package com.nishant.ticketing_backend.catalog.common.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UpdateShowRequest {
    private String title;
    private String description;
    private Integer durationMinutes;
    private String language;
    private String genre;
    private LocalDate releaseDate;
    private String rating;
    private String posterUrl;
    private String trailerUrl;
    private Boolean isDeleted;
}
