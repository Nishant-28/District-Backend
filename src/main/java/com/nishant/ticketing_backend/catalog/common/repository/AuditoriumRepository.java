package com.nishant.ticketing_backend.catalog.common.repository;

import com.nishant.ticketing_backend.catalog.user.model.Auditorium;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface AuditoriumRepository extends JpaRepository<Auditorium, UUID> {
    List<Auditorium> findByVenueId(UUID venueId);
}
