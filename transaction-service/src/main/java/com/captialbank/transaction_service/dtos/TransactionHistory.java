package com.captialbank.transaction_service.dtos;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransactionHistory(String accountNumber,
                                 String transactionType,
                                 BigDecimal amount,
                                 LocalDateTime transactionDate,
                                 BigDecimal balance) {
}
