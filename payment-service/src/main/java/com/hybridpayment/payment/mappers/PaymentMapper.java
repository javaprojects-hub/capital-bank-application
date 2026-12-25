package com.hybridpayment.payment.mappers;

import org.springframework.stereotype.Component;

import com.hybridpayment.payment.dto.PaymentRequest;
import com.hybridpayment.payment.dto.PaymentResponse;
import com.hybridpayment.payment.entity.Payment;

@Component
public class PaymentMapper {

    public static PaymentResponse toResponse(Payment payment) {
        return new PaymentResponse(
            payment.getPaymentReferenceId(),
            payment.getCustomerId(),
            payment.getMerchantId(),
            payment.getAmount(),
            payment.getCurrency(),
            payment.getPaymentStatus(),
            payment.getPaymentMethod(),
            payment.getDescription(),
            payment.getCreatedAt(),
            payment.getUpdatedAt()
        );
    }

    public static Payment toEntity(PaymentRequest paymentRequest) {
        Payment payment = new Payment();
        payment.setCustomerId(paymentRequest.customerId());
        payment.setMerchantId(paymentRequest.merchantId());
        payment.setIdempotencyKey(paymentRequest.idempotencyKey());
        payment.setAmount(paymentRequest.amount());
        payment.setCurrency(paymentRequest.currency());
        payment.setPaymentMethod(paymentRequest.paymentMethod());
        payment.setDescription(paymentRequest.description());
        return payment;
    }
}
