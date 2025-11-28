package com.nishant.ticketing_backend.catalog.screening.controller;

import com.nishant.ticketing_backend.catalog.common.dto.response.SeatAvailabilityResponse;
import com.nishant.ticketing_backend.catalog.screening.model.SeatInstance;
import com.nishant.ticketing_backend.catalog.screening.service.ScreeningService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/screenings")
@RequiredArgsConstructor
@Tag(name = "Screening Management", description = "APIs for managing movie screenings and seat availability")
public class ScreeningController {

    private final ScreeningService screeningService;

    @GetMapping("/{id}/seats")
    @Operation(summary = "Get seat map for screening", description = "Retrieves the seat map and availability for a specific screening")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Seat map retrieved successfully",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = SeatInstance.class))),
        @ApiResponse(responseCode = "404", description = "Screening not found")
    })
    public List<SeatInstance> findByScreeningId(@Parameter(description = "The unique identifier of the screening") @PathVariable UUID id) {
        return screeningService.getSeatMap(id);
    }

    @GetMapping("/{screeningId}/seats")
    @Operation(summary = "Get seat availability", description = "Get seat map with availability for a screening")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Seat availability retrieved"),
            @ApiResponse(responseCode = "404", description = "Screening not found")
    })
    public ResponseEntity<SeatAvailabilityResponse> getSeatAvailability(
            @Parameter(description = "Screening ID") @PathVariable UUID screeningId) {
        SeatAvailabilityResponse response = screeningService.getSeatAvailability(screeningId);
        return ResponseEntity.ok(response);
    }
}
