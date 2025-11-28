package com.nishant.ticketing_backend.catalog.booking.controller;

import com.nishant.ticketing_backend.catalog.booking.service.MovieService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/movies")
@RequiredArgsConstructor
@Tag(name = "Movie Booking", description = "APIs for managing Movie Ticket bookings")
public class MovieController {
    private final MovieService movieService;


}



//Request:
//GET /api/v1/movies?cityId=city_123