package com.hybridpayment.payment.consumer;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import com.hybridpayment.payment.dto.PaymentProviderRequest;
import com.hybridpayment.payment.events.PaymentInitiatedEvent;
import com.hybridpayment.payment.service.PaymentResultService;
import com.hybridpayment.payment.service.paymentProvider;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class PaymentProcessingConsumer {

    private final paymentProvider paymentProvider;

    private final PaymentResultService paymentResultService;


    @KafkaListener(topics = "payment-events", groupId = "payment-processing-group")
    public void processPayment(PaymentInitiatedEvent event) {

       var  request = new PaymentProviderRequest( 

        event.paymentReferenceId(),
                event.amount(),
                event.currency(),
                event.paymentMethod(),
                event.customerId(),
                "Wallet top-up",
                event.paymentReferenceId()
            );

        var response = paymentProvider.processPayment(request);

        paymentResultService.processResult(response);
    }
    
}
