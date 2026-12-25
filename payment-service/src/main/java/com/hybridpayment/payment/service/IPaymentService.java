package com.hybridpayment.payment.service;

import com.hybridpayment.payment.dto.PaymentRequest;
import com.hybridpayment.payment.dto.PaymentResponse;
import com.hybridpayment.payment.entity.Payment;

public interface IPaymentService {

    PaymentResponse createPayment(PaymentRequest request);

   // Payment getPaymentByReferenceId(String paymentReferenceId);
}
