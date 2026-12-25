package com.hybridpayment.payment.service;

import java.time.Instant;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.hybridpayment.payment.dto.PaymentProviderReponse;
import com.hybridpayment.payment.entity.OutboxEvent;
import com.hybridpayment.payment.entity.Payment;
import com.hybridpayment.payment.enums.PaymentStatus;
import com.hybridpayment.payment.enums.WalletCreditStatus;
import com.hybridpayment.payment.events.PaymentSuccessEvent;
import com.hybridpayment.payment.repository.OutboxRepository;
import com.hybridpayment.payment.repository.PaymentRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import tools.jackson.databind.ObjectMapper;

@Service
@RequiredArgsConstructor
public class PaymentResultService {

    private final PaymentRepository paymentRepository;
    private final OutboxRepository outboxRepository;
    private final ObjectMapper objectMapper;

    @Transactional
    public void processResult(
            PaymentProviderReponse response) {

        Payment payment = paymentRepository.findByPaymentReferenceId( response.paymentReferenceId())
                                .orElseThrow();

        
        if (payment.getPaymentStatus() == PaymentStatus.SUCCESS || 
             payment.getPaymentStatus() == PaymentStatus.FAILED) {

            return;
        }

        if (response.successful()) {

            payment.setPaymentStatus(PaymentStatus.SUCCESS);

            payment.setWalletCreditStatus(WalletCreditStatus.PENDING);

            payment.setProviderTransactionId(response.providerTransactionId());

            PaymentSuccessEvent event =new PaymentSuccessEvent(
                    UUID.randomUUID(),
                    payment.getPaymentReferenceId(),
                    payment.getCustomerId(),
                    payment.getAmount(),
                    payment.getCurrency(),
                    Instant.now()
                );

            saveOutboxEvent(event.eventId(),
                payment.getPaymentReferenceId(),
                "PAYMENT_SUCCESS",
                event
            );

        } else {

            payment.setPaymentStatus(PaymentStatus.FAILED);

            payment.setFailureReason( response.failureReason());

            payment.setFailureCode(response.failureCode());


        }
    }


    private void saveOutboxEvent(
            UUID eventId,
            String aggregateId,
            String eventType,
            Object eventPayload) {

        try {

            OutboxEvent outbox = new OutboxEvent();

            outbox.setId(eventId);
            outbox.setAggregateId(aggregateId);
            outbox.setEventType(eventType);
            outbox.setPayload(
                objectMapper.writeValueAsString(eventPayload)
            );

            outbox.setStatus("PENDING");
            outbox.setAttempts(0);
            outbox.setCreatedAt(Instant.now());
            outbox.setNextAttemptAt(Instant.now());

            outboxRepository.save(outbox);

        } catch (Exception e) {
            throw new IllegalStateException(
                "Unable to save outbox event", e
            );
        }
    }
}
