package com.hybridpayment.payment.events;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record PaymentSuccessEvent(

    UUID eventId,

    String paymentReferenceId,

    String customerReferenceId,

    BigDecimal amount,

    String currency,

    Instant occurredAt

) {}
