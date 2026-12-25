package com.hybridpayment.payment.service.impl;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import org.slf4j.Logger;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hybridpayment.payment.dto.PaymentRequest;
import com.hybridpayment.payment.dto.PaymentResponse;
import com.hybridpayment.payment.entity.OutboxEvent;
import com.hybridpayment.payment.entity.Payment;
import com.hybridpayment.payment.enums.PaymentStatus;
import com.hybridpayment.payment.enums.WalletCreditStatus;
import com.hybridpayment.payment.events.PaymentInitiatedEvent;
import com.hybridpayment.payment.mappers.PaymentMapper;
import com.hybridpayment.payment.repository.OutboxRepository;
import com.hybridpayment.payment.repository.PaymentRepository;
import com.hybridpayment.payment.service.IPaymentService;
import com.hybridpayment.payment.utility.PaymentHashUtil;
import com.hybridpayment.payment.utility.PaymentReferenceId;

import tools.jackson.databind.ObjectMapper;

@Service
@Transactional
public class PaymentServiceImpl implements IPaymentService {

    private final PaymentRepository paymentRepository;

    private final OutboxRepository outboxRepository;

   private final ObjectMapper objectMapper;

    private static final Logger logger = org.slf4j.LoggerFactory.getLogger(PaymentServiceImpl.class);

    public PaymentServiceImpl(PaymentRepository paymentRepository,
                              OutboxRepository outboxRepository,
                              ObjectMapper objectMapper) {

        this.paymentRepository = paymentRepository;
        this.outboxRepository = outboxRepository;
        this.objectMapper = objectMapper;
    }

@Override
@Transactional
public PaymentResponse createPayment(PaymentRequest paymentRequest) {

    validatePaymentRequest(paymentRequest);

    logger.info("Creating payment for amount: {}", paymentRequest.amount());

    String requestHash = PaymentHashUtil.calculateHash(paymentRequest);

    Optional<Payment> existingPayment = paymentRepository.
                                        findByIdempotencyKey(paymentRequest.idempotencyKey());

    if (existingPayment.isPresent()) {

         Payment existedPayment = existingPayment.get();

         if (!existedPayment.getRequestHash().equals(requestHash)) {
             logger.info("Payment already exists for idempotency key: {}", paymentRequest.idempotencyKey());
             throw new IllegalArgumentException("Idempotency key already used with different request data");
         }
         
        switch (existedPayment.getPaymentStatus()) {

            case PENDING: 
                logger.info("Payment is still pending for idempotency key: {}", paymentRequest.idempotencyKey());
                return PaymentMapper.toResponse(existedPayment);
            case SUCCESS:
                logger.info("Payment already succeeded for idempotency key: {}", paymentRequest.idempotencyKey());
                return PaymentMapper.toResponse(existedPayment);
            case FAILED:
                logger.info("Payment previously failed for idempotency key: {}", paymentRequest.idempotencyKey());
                return PaymentMapper.toResponse(existedPayment);
            default:
                logger.error("Unknown payment status for idempotency key: {}", paymentRequest.idempotencyKey());
                throw new IllegalStateException("Unknown payment status");
        }

     }

    Payment payment = PaymentMapper.toEntity(paymentRequest);
     
    payment.setPaymentReferenceId(PaymentReferenceId.generateReferenceId());
    payment.setRequestHash(requestHash);
    payment.setPaymentStatus(PaymentStatus.PENDING);
    payment.setWalletCreditStatus(WalletCreditStatus.NOT_STARTED);

    Payment savedPayment = paymentRepository.save(payment);

    PaymentInitiatedEvent event = new PaymentInitiatedEvent(

        UUID.randomUUID(),
        savedPayment.getPaymentReferenceId(),
        savedPayment.getAmount(),
        savedPayment.getCurrency(),
        savedPayment.getCustomerId(),
        savedPayment.getPaymentMethod().name(),
            Instant.now()
    );

    saveOutboxEvent(event.eventId(), 
                   savedPayment.getPaymentReferenceId(),  
                   "PAYMENT_REQUESTED", 
                   event);

    return PaymentMapper.toResponse(savedPayment);
}

    

private void saveOutboxEvent(UUID eventId, String aggregateId, String eventType, Object eventPayload) {

    try {

        OutboxEvent outbox = new OutboxEvent();

        outbox.setId(eventId);
        outbox.setAggregateId(aggregateId);
        outbox.setEventType(eventType);
        outbox.setPayload(objectMapper.writeValueAsString(eventPayload));

        outbox.setStatus("PENDING");
        outbox.setAttempts(0);
        outbox.setCreatedAt(Instant.now());
        outbox.setNextAttemptAt(Instant.now());

        outboxRepository.save(outbox);
    } catch (Exception e) {
        logger.error("Failed to save outbox event: {}", e.getMessage());

        throw new IllegalStateException("Unable to save outbox event", e);
}

}

private void validatePaymentRequest(PaymentRequest paymentRequest) {

    if (paymentRequest.amount() == null || paymentRequest.amount().compareTo(BigDecimal.ZERO) <= 0) {
        throw new IllegalArgumentException("Amount must be greater than zero");
    }
    if (paymentRequest.currency() == null || paymentRequest.currency().isEmpty()) {
        throw new IllegalArgumentException("Currency must not be empty");
    }
   
    if (paymentRequest.idempotencyKey() == null || paymentRequest.idempotencyKey().isEmpty()) {
        throw new IllegalArgumentException("Idempotency key must not be empty");
    }
    
    if (paymentRequest.merchantId() == null || paymentRequest.merchantId().isEmpty()) {
        throw new IllegalArgumentException("Merchant ID must not be empty");

    }
    if (paymentRequest.customerId() == null || paymentRequest.customerId().isEmpty()) {
        throw new IllegalArgumentException("Customer ID must not be empty");
    }

}

}
