package com.hybridpayment.payment.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.hybridpayment.payment.entity.Payment;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    Optional<Payment> findByPaymentReferenceId(String paymentReferenceId);

    Optional<Payment> findByIdempotencyKey(String idempotencyKey);
}
