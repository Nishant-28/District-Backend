package com.nishant.ticketing_backend.catalog.common.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SendVerificationEmailRequest {

    @NotBlank(message = "User ID is required")
    private String userId;
}
