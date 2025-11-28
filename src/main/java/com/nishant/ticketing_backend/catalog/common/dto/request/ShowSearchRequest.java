package com.nishant.ticketing_backend.catalog.common.dto.request;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ShowSearchRequest {
    private String city;           // Filter by city
    private String language;       // Filter by language
    private String genre;          // Filter by genre
    private String searchTerm;     // Search in title/description
    private LocalDate fromDate;    // Show screenings from this date
    private LocalDate toDate;      // Show screenings until this date
    private String sortBy;         // title, releaseDate, popularity
    private String sortOrder;      // asc, desc
}