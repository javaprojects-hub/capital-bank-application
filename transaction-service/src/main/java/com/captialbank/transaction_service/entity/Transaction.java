package com.captialbank.transaction_service.entity;

import com.captialbank.transaction_service.constants.TransactionStatus;
import com.captialbank.transaction_service.constants.TransactionType;
import jakarta.persistence.*;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "transactions",
        indexes = {
                @Index(name = "idx_transaction_reference",
                        columnList = "transaction_reference_id"),

                @Index(name = "idx_request_id",
                        columnList = "request_id"),

                @Index(name = "idx_account_number",
                        columnList = "account_number")
        }
)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Unique business transaction reference
     * Example: TXN202605110001
     */
    @Column(
            name = "transaction_reference_id",
            nullable = false,
            unique = true,
            length = 50
    )
    private String transactionReferenceId;

    /**
     * Used for idempotency
     */
    @Column(
            name = "request_id",
            nullable = false,
            unique = true,
            length = 100
    )
    private String requestId;

    @Column(
            name = "account_number",
            nullable = false,
            length = 20
    )
    private String accountNumber;

    @Column(
            name = "from_account",
            length = 20
    )
    private String fromAccount;

    @Column(
            name = "to_account",
            length = 20
    )
    private String toAccount;

    @Column(
            nullable = false,
            precision = 19,
            scale = 2
    )
    private BigDecimal amount;

    @Column(
            name = "balance_before",
            precision = 19,
            scale = 2
    )
    private BigDecimal balanceBefore;

    @Column(
            name = "balance_after",
            precision = 19,
            scale = 2
    )
    private BigDecimal balanceAfter;

    @Column(
            nullable = false,
            length = 3
    )
    private String currency;

    @Column(length = 255)
    private String remarks;

    @Column(name = "failure_reason", length = 500)
    private String failureReason;

    /**
     * Actual transaction business time
     */
    @Column(name = "transaction_date", nullable = false)
    private LocalDateTime transactionDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TransactionStatus status;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TransactionType transactionType;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    /**
     * Optimistic locking
     */
    @Version
    private Long version;

    @PrePersist
    public void prePersist() {

        this.createdAt = LocalDateTime.now();

        if (this.transactionDate == null) {
            this.transactionDate = LocalDateTime.now();
        }

        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    public void preUpdate() {

        this.updatedAt = LocalDateTime.now();
    }
}
