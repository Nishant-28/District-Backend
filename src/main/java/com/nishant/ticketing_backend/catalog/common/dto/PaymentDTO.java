package com.nishant.ticketing_backend.catalog.common.dto;

import com.nishant.ticketing_backend.catalog.common.enums.PaymentStatus;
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
public class PaymentDTO {
    private UUID paymentId;
    private BigDecimal amount;
    private PaymentStatus status;
    private String gatewayRef;
}