package com.captialbank.transaction_service.dtos;

import com.captialbank.transaction_service.constants.TransactionType;

import java.math.BigDecimal;

import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class TransactionRequest {
    @NotBlank(message = "Request id is required")
    private String requestId;

    @NotBlank(message = "Account number is required")
    private String accountNumber;
    @NotNull(message = "Amount is required")
    @Min(value = 1, message = "Amount must be greater than or equal to 1")
    private BigDecimal amount;
    private String currency;
    @Enumerated(EnumType.STRING)
    private TransactionType transactionType;
}
