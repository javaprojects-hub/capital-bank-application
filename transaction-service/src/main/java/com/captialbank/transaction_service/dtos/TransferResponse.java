package com.captialbank.transaction_service.dtos;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class TransferResponse {
    private String referenceId;
    private String fromAccountNumber;
    private String toAccountNumber;
    private BigDecimal sentAmount;
    private BigDecimal receivedAmount;
    private String transactionStatus;
    private LocalDateTime transactionDate;
}
