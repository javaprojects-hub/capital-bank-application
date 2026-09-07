package com.capital.captialsbank.dtos;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
@Data
public class AccountRequest {
    @NotNull(message = "User ID is required")
    private Long userId;

    @NotBlank(message = "Account type is required")
    private String accountType; // SAVINGS, CURRENT


    private String currency;

    @DecimalMin(value = "0.0", inclusive = true, message = "Initial balance cannot be negative")
    private BigDecimal initialDeposit;

    // Optional configs
    private BigDecimal dailyWithdrawalLimit;
    private BigDecimal minimumBalance;
}
