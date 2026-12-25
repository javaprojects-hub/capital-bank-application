package com.hybridpayment.payment.exceptions;

import org.springframework.http.HttpStatus;

public class PaymentNotFoundException extends BusinessException {

    public PaymentNotFoundException(String paymentReferenceId) {
        super(
            "Payment not found for reference: " + paymentReferenceId,
            HttpStatus.NOT_FOUND,
            "PAYMENT_NOT_FOUND"
        );
    }
}
