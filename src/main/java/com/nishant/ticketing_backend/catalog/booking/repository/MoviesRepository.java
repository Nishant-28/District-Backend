package com.nishant.ticketing_backend.catalog.booking.repository;

import com.nishant.ticketing_backend.catalog.booking.model.Booking;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface MoviesRepository extends JpaRepository<Booking, UUID> {
    List<Booking> findByUserId_IdOrderByCreatedAtDesc(UUID userId);
}
