package com.nishant.ticketing_backend.catalog.screening.repository;

import com.nishant.ticketing_backend.catalog.screening.model.Screening;
import io.lettuce.core.dynamic.annotation.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface ScreeningRepository extends JpaRepository<Screening, UUID> {
        List<Screening> findByShowId(UUID showId);

        @Query("SELECT s FROM Screening s WHERE s.show.id = :showId " +
                        "AND s.isDeleted = false AND s.startsAt >= CURRENT_TIMESTAMP " +
                        "ORDER BY s.startsAt ASC")
        List<Screening> findActiveScreeningsByShowId(@Param("showId") UUID showId);

        // Find screenings in a city
        @Query("SELECT s FROM Screening s " +
                        "JOIN s.auditorium a " +
                        "JOIN a.venue v " +
                        "WHERE v.city = :city " +
                        "AND s.isDeleted = false " +
                        "AND s.startsAt >= CURRENT_TIMESTAMP " +
                        "ORDER BY s.startsAt ASC")
        List<Screening> findScreeningsByCity(@Param("city") String city);

        // Find screenings for a show in a specific city
        @Query("SELECT s FROM Screening s " +
                        "JOIN s.auditorium a " +
                        "JOIN a.venue v " +
                        "WHERE s.show.id = :showId " +
                        "AND v.city = :city " +
                        "AND s.isDeleted = false " +
                        "AND s.startsAt >= CURRENT_TIMESTAMP " +
                        "ORDER BY s.startsAt ASC")
        List<Screening> findScreeningsByShowAndCity(
                        @Param("showId") UUID showId,
                        @Param("city") String city);

        // Find screenings in date range
        @Query("SELECT s FROM Screening s " +
                        "WHERE s.show.id = :showId " +
                        "AND s.isDeleted = false " +
                        "AND s.startsAt BETWEEN :startDate AND :endDate " +
                        "ORDER BY s.startsAt ASC")
        List<Screening> findScreeningsByShowAndDateRange(
                        @Param("showId") UUID showId,
                        @Param("startDate") Instant startDate,
                        @Param("endDate") Instant endDate);

        // Check for overlapping screenings in the same auditorium
        @Query("SELECT COUNT(s) FROM Screening s " +
                        "WHERE s.auditorium.id = :auditoriumId " +
                        "AND s.isDeleted = false " +
                        "AND ((s.startsAt <= :startsAt AND s.endsAt > :startsAt) " +
                        "OR (s.startsAt < :endsAt AND s.endsAt >= :endsAt) " +
                        "OR (s.startsAt >= :startsAt AND s.endsAt <= :endsAt))")
        Long countOverlappingScreenings(
                        @Param("auditoriumId") UUID auditoriumId,
                        @Param("startsAt") Instant startsAt,
                        @Param("endsAt") Instant endsAt);
}
