package com.nishant.ticketing_backend.catalog.common.dto.request;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateScreeningRequest {
    @NotNull
    private UUID showId;

    @NotNull
    private UUID auditoriumId;

    @NotNull
    @Future
    private Instant startsAt;
}
