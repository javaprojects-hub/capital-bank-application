package com.hybridpayment.payment.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

import com.hybridpayment.payment.enums.PaymentMethod;
import com.hybridpayment.payment.enums.PaymentStatus;

public record PaymentResponse (

    String paymentReferenceId,
    String customerId,
    String merchantId,
    BigDecimal amount,
    String currency,
    PaymentStatus paymentStatus,
    PaymentMethod paymentMethod,
    String description,
    OffsetDateTime createdAt,
    OffsetDateTime updatedAt
) {
}
