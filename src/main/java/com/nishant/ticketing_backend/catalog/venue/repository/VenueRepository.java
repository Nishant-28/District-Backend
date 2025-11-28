package com.nishant.ticketing_backend.catalog.venue.repository;

import com.nishant.ticketing_backend.catalog.venue.model.Venue;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface VenueRepository extends JpaRepository<Venue, UUID> {
    List<Venue> findByCity(String city);
    List<Venue> findByCityAndState(String city, String state);
}