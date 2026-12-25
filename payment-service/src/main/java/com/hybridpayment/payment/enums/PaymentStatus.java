package com.hybridpayment.payment.enums;

public enum PaymentStatus {

    CREATED,
    PENDING,
    PROCESSING,
    SUCCESS,
    COMPENSATING,
    FAILED,
    REQUIRES_REVIEW;

    private PaymentStatus() {
    }
   
}
