package com.capital.captialsbank.events;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record MoneyDepositEvent(UUID eventId,
                                String accountNumber,
                                /* MARKED: BigDecimal avoids binary floating-point money errors. */
                                BigDecimal amount,
                                BigDecimal availableBalance,
                                String status,
                                LocalDateTime createdAt  ) {

}
