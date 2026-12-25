package com.hybridpayment.payment.entity;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.hybridpayment.payment.enums.PaymentMethod;
import com.hybridpayment.payment.enums.PaymentStatus;
import com.hybridpayment.payment.enums.WalletCreditStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(
    name = "payments",
    indexes = {
        @Index(name = "idx_payments_customer_id", columnList = "customer_id"),
        @Index(name = "idx_payments_merchant_id", columnList = "merchant_id"),
        @Index(name = "idx_idempotency_key", columnList = "idempotency_key"),
        @Index(name = "idx_payments_status", columnList = "status")
    },
    uniqueConstraints = @UniqueConstraint(
        name = "uk_payment_id",
        columnNames = "payment_reference_id"
    )
)
@Getter
@Setter
@NoArgsConstructor
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @Column(name = "payment_reference_id", nullable = false, unique = true, length = 50)
    private String paymentReferenceId;

    @NotNull
    @Column(name = "customer_id", nullable = false, length = 50)
    private String customerId;

    @NotNull
    @Column(name = "merchant_id", nullable = false, length = 50)
    private String merchantId;

    @Column(name = "idempotency_key", length = 20, unique = true)
    private String idempotencyKey;

    @NotNull
    @Column(name = "total_amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    @NotNull
    @Column(name = "currency", nullable = false, length = 3)
    private String currency;

    @NotNull
    @Column(name = "status", nullable = false, length = 30)
    @Enumerated(EnumType.STRING)
    private PaymentStatus paymentStatus;

    @Column(name = "description", length = 255)
    private String description;

    @Column(name = "request_hash", length = 64, nullable = false)
    @NotNull
    private String requestHash;

    @Column(name = "wallet_credit_status", length = 30)
    @Enumerated(EnumType.STRING)
    private WalletCreditStatus walletCreditStatus;

    @NotNull
    @Column(name = "payment_method", length = 30)
    @Enumerated(EnumType.STRING)
    private PaymentMethod paymentMethod;

    @NotNull
    private String providerTransactionId;

    private String failureReason;

    private String failureCode;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;
}
