package com.nishant.ticketing_backend.catalog.show.repository;

import com.nishant.ticketing_backend.catalog.show.model.Show;
import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ShowRepository extends JpaRepository<Show, UUID> {
        List<Show> findAll();

        List<Show> findByIsDeletedFalse();

        List<Show> findByLanguageAndIsDeletedFalse(String language);

        List<Show> findByGenreAndIsDeletedFalse(String genre);

        @Query("SELECT DISTINCT s FROM Show s " +
                        "JOIN s.screenings scr " +
                        "JOIN scr.auditorium a " +
                        "JOIN a.venue v " +
                        "WHERE v.city = :city " +
                        "AND s.isDeleted = false " +
                        "AND scr.isDeleted = false " +
                        "AND scr.startsAt >= CURRENT_TIMESTAMP")
        List<Show> findShowsByCity(@Param("city") String city);

        @Query("SELECT DISTINCT s FROM Show s " +
                        "LEFT JOIN s.screenings scr " +
                        "LEFT JOIN scr.auditorium a " +
                        "LEFT JOIN a.venue v " +
                        "WHERE s.isDeleted = false " +
                        "AND (:city IS NULL OR v.city = :city) " +
                        "AND (:language IS NULL OR s.language = :language) " +
                        "AND (:genre IS NULL OR s.genre = :genre) " +
                        "AND (:searchTerm IS NULL OR " +
                        "     LOWER(s.title) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
                        "     LOWER(s.description) LIKE LOWER(CONCAT('%', :searchTerm, '%')))")
        List<Show> searchShowsWithFilters(
                        @Param("city") String city,
                        @Param("language") String language,
                        @Param("genre") String genre,
                        @Param("searchTerm") String searchTerm);

        Optional<Show> findByIdAndIsDeletedFalse(UUID id);
}