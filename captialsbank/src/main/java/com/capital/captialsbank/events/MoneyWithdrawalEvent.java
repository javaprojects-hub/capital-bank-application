package com.capital.captialsbank.events;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/* MARKED: Versioned transaction event with exact decimal money values. */
public record MoneyWithdrawalEvent(
        UUID eventId,
        String accountNumber,
        BigDecimal amount,
        BigDecimal availableBalance,
        String status,
        LocalDateTime createdAt) {
}
