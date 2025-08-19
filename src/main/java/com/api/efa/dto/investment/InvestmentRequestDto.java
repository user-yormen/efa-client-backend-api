package com.api.efa.dto.investment;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@Builder
public class InvestmentRequestDto {

    UUID id;
    
    @NotNull(message = "Instrument ID is required")
    private UUID instrumentId;
    
    @NotNull(message = "Investment amount is required")
    @DecimalMin(value = "0.00", inclusive = false, message = "Amount must be greater than 0")
    private BigDecimal amount;
    
    // User ID will be extracted from the authentication token
}
