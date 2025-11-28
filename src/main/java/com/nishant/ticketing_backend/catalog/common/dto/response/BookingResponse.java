package com.nishant.ticketing_backend.catalog.common.dto.response;

import com.nishant.ticketing_backend.catalog.common.dto.PaymentDTO;
import com.nishant.ticketing_backend.catalog.common.dto.SeatDTO;
import com.nishant.ticketing_backend.catalog.common.enums.BookingStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookingResponse {
    private UUID bookingId;
    private UUID userId;
    private UUID screeningId;
    private List<SeatDTO> seats;
    private BigDecimal totalAmount;
    private BookingStatus status;
    private PaymentDTO payment;
    private Instant createdAt;
}