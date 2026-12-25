package com.hybridpayment.payment.service.impl;

import java.time.Instant;

import org.springframework.stereotype.Service;

import com.hybridpayment.payment.dto.PaymentProviderReponse;
import com.hybridpayment.payment.dto.PaymentProviderRequest;
import com.hybridpayment.payment.service.paymentProvider;


@Service
public class PointBankPaymentProvider implements paymentProvider {

    @Override
    public PaymentProviderReponse processPayment(PaymentProviderRequest request) {
        

        return new PaymentProviderReponse(
            true,
            "PB-" + Instant.now().toEpochMilli(),
            request.paymentReferenceId(),
           "COMPLETED",
            null,
            null,
            Instant.now()
        );
    }


   

}

