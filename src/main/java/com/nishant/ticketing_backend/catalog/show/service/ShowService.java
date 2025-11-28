package com.nishant.ticketing_backend.catalog.show.service;

import com.nishant.ticketing_backend.catalog.common.dto.request.CreateShowRequest;
import com.nishant.ticketing_backend.catalog.common.dto.request.ShowSearchRequest;
import com.nishant.ticketing_backend.catalog.common.dto.request.UpdateShowRequest;
import com.nishant.ticketing_backend.catalog.common.dto.response.ShowResponse;
import com.nishant.ticketing_backend.catalog.screening.model.Screening;
import com.nishant.ticketing_backend.catalog.show.model.Show;
import com.nishant.ticketing_backend.catalog.screening.repository.ScreeningRepository;
import com.nishant.ticketing_backend.catalog.show.repository.ShowRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ShowService {

    private final ShowRepository showRepository;
    private final ScreeningRepository screeningRepository;

    @Transactional(readOnly = true)
    public List<ShowResponse> getAllShows() {
        List<Show> shows = showRepository.findByIsDeletedFalse();
        List<ShowResponse> responses = new ArrayList<>();
        for (Show show : shows) {
            responses.add(mapToShowResponse(show));
        }
        return responses;
    }

    @Transactional(readOnly = true)
    public ShowResponse getShowById(UUID id) {
        Show show = showRepository.findByIdAndIsDeletedFalse(id).orElseThrow();
        return mapToShowResponse(show);
    }

    @Transactional(readOnly = true)
    public List<ShowResponse> searchShows(ShowSearchRequest request) {
        List<Show> shows = showRepository.searchShowsWithFilters(
                request.getCity(),
                request.getLanguage(),
                request.getGenre(),
                request.getSearchTerm()
        );

        return shows.stream()
                .map((this::mapToShowResponse))
                .collect(Collectors.toList());
    }

    @Transactional
    private List<ShowResponse> getShowsByCity(String city) {
        List<Show> showsByCity = showRepository.findShowsByCity(city);

        return showsByCity.stream()
                .map(this::mapToShowResponse)
                .toList();
    }

    @Transactional
    public ShowResponse createShow(CreateShowRequest request) {
        Show show = Show.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .durationMinutes(request.getDurationMinutes())
                .language(request.getLanguage())
                .genre(request.getGenre())
                .releaseDate(request.getReleaseDate())
                .rating(request.getRating())
                .posterUrl(request.getPosterUrl())
                .trailerUrl(request.getTrailerUrl())
                .isDeleted(false)
                .build();

        show = showRepository.save(show);

        return mapToShowResponse(show);
    }

    @Transactional
    public ShowResponse updateShow(UUID id, UpdateShowRequest request) {
        Show show = showRepository.findById(id).orElseThrow();

        if (request.getTitle() != null) {
            show.setTitle(request.getTitle());
        }
        if (request.getDescription() != null) {
            show.setDescription(request.getDescription());
        }
        if (request.getDurationMinutes() != null) {
            show.setDurationMinutes(request.getDurationMinutes());
        }
        if (request.getLanguage() != null) {
            show.setLanguage(request.getLanguage());
        }
        if (request.getGenre() != null) {
            show.setGenre(request.getGenre());
        }
        if (request.getReleaseDate() != null) {
            show.setReleaseDate(request.getReleaseDate());
        }
        if (request.getRating() != null) {
            show.setRating(request.getRating());
        }
        if (request.getPosterUrl() != null) {
            show.setPosterUrl(request.getPosterUrl());
        }
        if (request.getTrailerUrl() != null) {
            show.setTrailerUrl(request.getTrailerUrl());
        }
        if (request.getIsDeleted() != null) {
            show.setIsDeleted(request.getIsDeleted());
        }
        show = showRepository.save(show);
        return mapToShowResponse(show);
    }

    @Transactional
    public void deleteShow(UUID id) {
        Show show = showRepository.findById(id).orElseThrow();
        show.setIsDeleted(true);
        show = showRepository.save(show);
    }

    @Transactional
    public List<Screening> getScreeningsByShowId(UUID showId) {
        return screeningRepository.findActiveScreeningsByShowId(showId);
    }

    private ShowResponse mapToShowResponse(Show show) {
        int screeningCount = screeningRepository.findActiveScreeningsByShowId(show.getId()).size();
        Instant instant = Instant.now();
        return ShowResponse.builder()
                .id(show.getId())
                .title(show.getTitle())
                .description(show.getDescription())
                .durationMinutes(show.getDurationMinutes())
                .language(show.getLanguage())
                .genre(show.getGenre())
                .releaseDate(show.getReleaseDate())
                .rating(show.getRating())
                .posterUrl(show.getPosterUrl())
                .trailerUrl(show.getTrailerUrl())
                .isDeleted(String.valueOf(show.getIsDeleted()))
                .createdAt(instant)
                .updatedAt(instant)
                .totalScreenings(Instant.ofEpochSecond(screeningCount))
                .build();
    }

    public List<Screening> findByShowId(UUID id){
        return screeningRepository.findByShowId(id);
    }

    public ShowResponse getShowByMovieId(UUID showsId) {
        Optional<Show> shows = showRepository.findById(showsId);
        ShowResponse showResponse = shows.map(this::mapToShowResponse).orElse(null);
        return showResponse;
    }
}
