package com.hybridpayment.payment.service;

import com.hybridpayment.payment.dto.PaymentProviderReponse;
import com.hybridpayment.payment.dto.PaymentProviderRequest;

public interface paymentProvider {

    PaymentProviderReponse processPayment(PaymentProviderRequest request);
}
