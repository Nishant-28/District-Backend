package com.nishant.ticketing_backend.catalog.common.dto.response;

import com.nishant.ticketing_backend.catalog.common.dto.SeatDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SeatAvailabilityResponse {
    private UUID screeningId;
    private List<SeatDTO> availableSeats;
    private List<SeatDTO> bookedSeats;
    private int totalSeats;
    private int availableCount;
}