package com.hybridpayment.payment.dto;

import java.math.BigDecimal;

public record PaymentProviderRequest(
    String paymentReferenceId,

    BigDecimal amount,

    String currency,

    String paymentMethod,

    String customerReferenceId,

    String description,

    String idempotencyKey
) {

}
