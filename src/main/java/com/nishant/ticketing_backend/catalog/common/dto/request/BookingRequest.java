package com.nishant.ticketing_backend.catalog.common.dto.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookingRequest {
    @NotNull
    private UUID userId;

    @NotNull
    private UUID screeningId;

    @NotEmpty
    private List<UUID> seatIds;
}