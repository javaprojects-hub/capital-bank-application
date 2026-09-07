package com.capitals.bank.cards_service.dtos;

import com.capitals.bank.cards_service.enums.CardNetwork;
import com.capitals.bank.cards_service.enums.CardType;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class IssueCardRequest {

    @NotNull(message = "account_id is required")
    private Long accountId;

    @NotNull(message = "customer_id is required")
    private Long customerId;

    @NotBlank(message = "card_holder_name is required")
    @Size(min = 2, max = 100, message = "card_holder_name must be between 2 and 100 characters")
    private String cardHolderName;

    @NotNull(message = "card_type is required")
    @Enumerated(EnumType.STRING)
    private CardType cardType;

    @NotNull(message = "card_network is required")
    @Enumerated(EnumType.STRING)
    private CardNetwork cardNetwork;

    @NotNull(message = "daily_limit is required")
    @DecimalMin(value = "1.00", message = "daily_limit must be at least 1.00")
    private BigDecimal dailyLimit;

    @NotNull(message = "monthly_limit is required")
    @DecimalMin(value = "1.00", message = "monthly_limit must be at least 1.00")
    private BigDecimal monthlyLimit;

    @NotNull(message = "per_transaction_limit is required")
    @DecimalMin(value = "1.00", message = "per_transaction_limit must be at least 1.00")
    private BigDecimal perTransactionLimit;

    @NotNull(message = "credit_limit is required")
    @DecimalMin(value = "1.00", message = "credit_limit must be at least 1.00")
    private BigDecimal creditLimit;


}
