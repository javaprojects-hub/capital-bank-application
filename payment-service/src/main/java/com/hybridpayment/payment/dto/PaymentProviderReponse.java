package com.hybridpayment.payment.dto;

import java.time.Instant;

public record PaymentProviderReponse(

    boolean successful,

    String providerTransactionId,

    String paymentReferenceId,

    String providerPaymentStatus,

    String failureCode,

    String failureReason,

    Instant processedAt

) {

}
