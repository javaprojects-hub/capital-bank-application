package com.captialbank.transaction_service.dtos;

import java.math.BigDecimal;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class TransactionLimitRequest {

    @NotBlank(message = "Account type cannot be blank")
    private String accountType;

    @NotBlank(message = "Transaction type cannot be blank")
    private String transactionType;

    @NotNull(message = "Amount cannot be null")
    @Min(value = 1, message = "Amount cannot be negative")
    @Max(value = 1000000, message = "Amount cannot exceed 1000000")
    private BigDecimal amount;

    @NotNull(message = "Per transaction limit cannot be null")
    @Min(value = 1, message = "Per transaction limit cannot be negative")
    @Max(value = 1000000, message = "Per transaction limit cannot exceed 1000000")
    private BigDecimal perTransactionLimit;
}
