package com.capitals.bank.cards_service.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "card_transactions", indexes = {
        @Index(name = "idx_ct_card_id", columnList = "cardId"),
        @Index(name = "idx_ct_created_at", columnList = "createdAt")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CardTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long cardId;

    @Column(name = "account_id", nullable = false)
    private Long accountId;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false, length = 3)
    private String currency;

    @Column(nullable = false, length = 100)
    private String merchantName;

    @Column(length = 50)
    private String merchantCategory;

    @Column(length = 50)
    private String transactionType;

    @Column(length = 20)
    private String status;

    @Column(length = 255)
    private String declineReason;

    @Column(length = 100)
    private String referenceNumber;

    private boolean isInternational;

    private boolean isContactless;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;
}
