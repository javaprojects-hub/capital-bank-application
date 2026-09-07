package com.capitals.bank.cards_service.dtos;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class UpdateLimitRequest {

    @NotNull(message = "daily limit is required")
    @DecimalMin(value = "0.01", message = "daily limit must be greater than 0")
    private BigDecimal dailyLimit;

    @NotNull(message = "monthly limit is required")
    @DecimalMin(value = "1.00")
    private BigDecimal monthlyLimit;

    @NotNull(message = "per transaction limit is required")
    @DecimalMin(value = "1.00")
    private BigDecimal perTransactionLimit;
}
