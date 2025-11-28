package com.nishant.ticketing_backend.catalog.common.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ScreeningResponse {
    private UUID id;
    private UUID showId;
    private String showTitle;
    private UUID auditoriumId;
    private String auditoriumName;
    private UUID venueId;
    private String venueName;
    private String city;
    private Instant startsAt;
    private Instant endsAt;
    private Integer availableSeats;
    private Integer totalSeats;
    private Boolean isDeleted;
}
