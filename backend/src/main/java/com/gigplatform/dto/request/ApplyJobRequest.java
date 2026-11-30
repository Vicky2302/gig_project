package com.gigplatform.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApplyJobRequest {

    @NotNull(message = "Proposed price is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Proposed price must be positive")
    private BigDecimal proposedPrice;

    @Size(max = 2000, message = "Message must not exceed 2000 characters")
    private String message;
}
