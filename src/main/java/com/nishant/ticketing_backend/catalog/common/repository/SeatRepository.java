package com.nishant.ticketing_backend.catalog.common.repository;

import com.nishant.ticketing_backend.catalog.user.model.Seat;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface SeatRepository extends JpaRepository<Seat, UUID> {

}
