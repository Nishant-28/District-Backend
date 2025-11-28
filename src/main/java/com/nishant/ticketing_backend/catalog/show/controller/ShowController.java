package com.nishant.ticketing_backend.catalog.show.controller;

import com.nishant.ticketing_backend.catalog.common.dto.response.ShowResponse;
import com.nishant.ticketing_backend.catalog.screening.model.Screening;
import com.nishant.ticketing_backend.catalog.show.model.Show;
import com.nishant.ticketing_backend.catalog.show.service.ShowService;
import lombok.RequiredArgsConstructor;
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
@RequestMapping("/api/v1/shows")
@RequiredArgsConstructor
@Tag(name = "Show Management", description = "APIs for managing shows and their screenings")
public class ShowController {

    private final ShowService showService;

    @GetMapping
    @Operation(summary = "Get all shows", description = "Retrieves a list of all available shows")
    @ApiResponse(responseCode = "200", description = "List of shows retrieved successfully",
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = Show.class)))
    public List<ShowResponse> getAllShows() {
        return showService.getAllShows();
    }

    @GetMapping("/{showId}/screenings")
    @Operation(summary = "Get screenings by show ID", description = "Retrieves all screenings for a specific show")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Screenings retrieved successfully",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = Screening.class))),
        @ApiResponse(responseCode = "404", description = "Show not found")
    })
    public List<Screening> getPerformancesByShowId(@Parameter(description = "The unique identifier of the show") @PathVariable UUID showId){
        return showService.findByShowId(showId);
    }

    // GET /api/v1/shows/movies/{movieId} - Get movie details by ID
    @GetMapping("/movies/{movieId}")
    @Operation(summary = "Get show details by movie ID", description = "Retrieves show details for a specific movie ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Show details retrieved successfully",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = Show.class))),
        @ApiResponse(responseCode = "404", description = "Show not found for the given movie ID")
    })
    public ShowResponse getShowByMovieId(@Parameter(description = "The unique identifier of the) movie") @PathVariable UUID movieId){
        return showService.getShowByMovieId(movieId); // movieId is showsId
    }

}
