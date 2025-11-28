package com.nishant.ticketing_backend.catalog.common.repository;

import com.nishant.ticketing_backend.catalog.common.enums.SeatStatus;
import com.nishant.ticketing_backend.catalog.screening.model.SeatInstance;
import io.lettuce.core.dynamic.annotation.Param;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

public interface SeatInstanceRepository extends JpaRepository<SeatInstance, UUID> {
    List<SeatInstance> findByScreeningId(UUID id);

    @Lock(LockModeType.OPTIMISTIC)
    @Query("SELECT si FROM SeatInstance si WHERE si.screening.id = :screeningId AND si.seat.id IN :seatIds")
    List<SeatInstance> findByScreeningIdAndSeatIdInWithLock(
            @Param("screeningId") UUID screeningId,
            @Param("seatIds") List<UUID> seatIds
    );

    @Query("SELECT si FROM SeatInstance si WHERE si.screening.id = :screeningId AND si.status = :status")
    List<SeatInstance> findByScreeningIdAndStatus(
            @Param("screeningId") UUID screeningId,
            @Param("status") SeatStatus status
    );
}
