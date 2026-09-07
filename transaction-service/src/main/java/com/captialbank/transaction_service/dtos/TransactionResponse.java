package com.captialbank.transaction_service.dtos;

import com.captialbank.transaction_service.constants.TransactionStatus;
import com.captialbank.transaction_service.constants.TransactionType;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
@Data
@Builder
public class TransactionResponse {
    private String transactionReferenceId;
    private String requestId;
    private String accountNumber;
    private BigDecimal receivedAmount;
    private String currency;
    @Enumerated(EnumType.STRING)
    private TransactionType transactionType;
    @Enumerated(EnumType.STRING)
    private TransactionStatus status;
    private LocalDateTime transactionDate;
}
