package com.nishant.ticketing_backend.catalog.common.dto;

import com.nishant.ticketing_backend.catalog.common.enums.SeatStatus;
import com.nishant.ticketing_backend.catalog.common.enums.SeatType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SeatDTO {
    private UUID seatId;
    private String rowLabel;
    private Integer seatNumber;
    private SeatType seatType;
    private SeatStatus status;
    private BigDecimal price;
}