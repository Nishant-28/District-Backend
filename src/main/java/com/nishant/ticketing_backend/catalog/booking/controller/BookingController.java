package com.nishant.ticketing_backend.catalog.booking.controller;

import com.nishant.ticketing_backend.catalog.common.dto.request.BookingRequest;
import com.nishant.ticketing_backend.catalog.common.dto.response.BookingResponse;
import com.nishant.ticketing_backend.catalog.booking.service.MovieService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/movies")
@RequiredArgsConstructor
@Tag(name = "Movie Booking", description = "APIs for managing Movie Ticket bookings")
public class BookingController {

    private final MovieService movieService;

    @PostMapping("/{holdId}/confirm")
    @Operation(summary = "Confirm a booking", description = "Confirms a previously held booking by its hold ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Booking confirmed successfully"),
        @ApiResponse(responseCode = "404", description = "Hold not found or already expired"),
        @ApiResponse(responseCode = "400", description = "Invalid hold ID or booking cannot be confirmed")
    })
    public boolean confirmBooking(@Parameter(description = "The unique identifier of the hold to confirm") @PathVariable("holdId") UUID holdId){
        return movieService.confirmBooking(holdId);
    }

    @PostMapping()
    @Operation(summary = "Create a new booking", description = "Books selected seats for a screening")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Booking created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request"),
            @ApiResponse(responseCode = "409", description = "Seats already booked")
    })
    public ResponseEntity<BookingResponse> createBooking(@RequestBody BookingRequest bookingRequest) {
        BookingResponse response = movieService.createBooking(bookingRequest);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/{bookingId}")
    @Operation(summary = "Get booking details", description = "Retrieve booking information by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Booking found"),
            @ApiResponse(responseCode = "404", description = "Booking not found")
    })
    public ResponseEntity<BookingResponse> getBooking(
            @Parameter(description = "Booking ID") @PathVariable UUID bookingId) {
        BookingResponse response = movieService.getBooking(bookingId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/bookings/user/{userId}")
    @Operation(summary = "Get user bookings", description = "Retrieve all bookings for a user")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Bookings retrieved successfully")
    })
    public ResponseEntity<List<BookingResponse>> getUserBookings(@PathVariable UUID userId) {
        List<BookingResponse> list = movieService.getUserBookings(userId);
        return ResponseEntity.ok(list);
    }
}
