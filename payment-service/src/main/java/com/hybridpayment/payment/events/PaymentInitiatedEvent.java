package com.hybridpayment.payment.events;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;


public record PaymentInitiatedEvent(

        UUID eventId,
        String paymentReferenceId,
        BigDecimal amount,
        String currency,
        String customerId,
        String paymentMethod,
        Instant occurredAt
) {

}
