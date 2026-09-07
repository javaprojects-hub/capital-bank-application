package com.capitals.bank.cards_service.dtos;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class CardTransactionResponse {
    private Long id;
    private Long cardId;
    private Long accountId;
    private String maskedCardNumber;
    private BigDecimal amount;
    private String currency;
    private String merchantName;
    private String merchantCategory;
    private String transactionType;
    private String status;
    private String declineReason;
    private String referenceNumber;
    private boolean isInternational;
    private boolean isContactless;
    private LocalDateTime createdAt;
}
