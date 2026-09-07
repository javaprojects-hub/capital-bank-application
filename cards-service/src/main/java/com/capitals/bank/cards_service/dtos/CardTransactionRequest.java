package com.capitals.bank.cards_service.dtos;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class CardTransactionRequest {
    @NotNull(message = "card id is required")
    private Long cardId;

    @NotNull(message = "account_id")
    private Long accountId;

    @NotNull(message = "amount is required")
    @DecimalMin(value = "0.01", message = "amount must be greater than 0")
    private BigDecimal amount;

    @NotNull(message = "currency is required")
    @Size(min = 3, max = 3, message = "currency must be 3 characters")
    private String currency;

    @NotNull(message = "merchant name is required")
    @Size(max = 100, message = "merchant name must be between 1 and 100 characters")
    private String merchantName;

    @NotNull(message = "merchant category is required")
    @Size(max = 100, message = "merchant category must be between 1 and 100 characters")
    private String merchantCategory;

    @NotNull(message = "transaction type is required")
    private String transactionType;

    @NotNull(message = "pin is required")
    @Pattern(regexp = "\\d{4}", message = "pin must be 4 digits")
    private String pin;

    private boolean international;
    private boolean contactless;
    private boolean online;
    private boolean atm;
}
