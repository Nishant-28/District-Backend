package com.nishant.ticketing_backend.catalog.common.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateShowRequest {
    @NotBlank(message = "Title is required")
    private String title;

    private String description;

    @NotBlank()
    @Min(value = 1, message = "Duration must be at least 1 minute")
    private Integer durationMinutes;

    @NotBlank(message = "Language is required")
    private String language;

    private String genre;

    private LocalDate releaseDate;

    private String rating;

    private String posterUrl;

    private String trailerUrl;
}
