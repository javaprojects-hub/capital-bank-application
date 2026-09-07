package com.capitals.bank.cards_service.entity;

import com.capitals.bank.cards_service.enums.BlockReason;
import com.capitals.bank.cards_service.enums.CardNetwork;
import com.capitals.bank.cards_service.enums.CardStatus;
import com.capitals.bank.cards_service.enums.CardType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;


@Entity
@Table(name = "cards", indexes = {
        @Index(name = "idx_card_account_id", columnList = "accountId"),
        @Index(name = "idx_card_number", columnList = "cardNumber", unique = true),
        @Index(name = "idx_card_status", columnList = "status")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Card {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "card_id")
    private Long cardId;

    @Column(nullable = false, unique = true, length = 16)
    private String cardNumber;

    @Column(nullable = false)
    private Long accountId;

    @Column(nullable = false)
    private Long customerId;

    @Column(nullable = false, length = 100)
    private String cardHolderName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CardType cardType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CardNetwork network;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CardStatus status;

    @Column(nullable = false)
    private LocalDate expiryDate;

    @Column(nullable = false, length = 60)
    private String cvvHash;

    @Column(nullable = false, length = 60)
    private String pinHash;


    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal dailyLimit;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal monthlyLimit;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal perTransactionLimit;

    @Column(nullable = false, precision = 15, scale = 2)
    @Builder.Default
    private BigDecimal usedDailyAmount = BigDecimal.ZERO;

    @Column(nullable = false, precision = 15, scale = 2)
    @Builder.Default
    private BigDecimal usedMonthlyAmount = BigDecimal.ZERO;


    @Column(nullable = false)
    @Builder.Default
    private boolean onlineTransactionsEnabled = true;

    @Column(nullable = false)
    @Builder.Default
    private boolean internationalTransactionsEnabled = false;

    @Column(nullable = false)
    @Builder.Default
    private boolean contactlessEnabled = true;

    @Column(nullable = false)
    @Builder.Default
    private boolean atmWithdrawalEnabled = true;


    @Column(precision = 15, scale = 2)
    private BigDecimal creditLimit;
    @Column(precision = 15, scale = 2)
    private BigDecimal availableCredit;


    @Enumerated(EnumType.STRING)
    private BlockReason blockReason;

    private LocalDateTime blockedAt;

    @Column(length = 255)
    private String blockRemarks;


    @Column(nullable = false)
    @Builder.Default
    private int wrongPinAttempts = 0;


    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;

    private LocalDateTime activatedAt;
    private LocalDateTime lastUsedAt;
}
