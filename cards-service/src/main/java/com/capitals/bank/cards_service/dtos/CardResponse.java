package com.capitals.bank.cards_service.dtos;

import com.capitals.bank.cards_service.enums.BlockReason;
import com.capitals.bank.cards_service.enums.CardNetwork;
import com.capitals.bank.cards_service.enums.CardStatus;
import com.capitals.bank.cards_service.enums.CardType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CardResponse {




    private Long id;
    private String maskedCardNumber;
    private String last4Digits;
    private Long accountId;
    private Long customerId;
    private String cardHolderName;
    private CardType cardType;
    private CardNetwork network;
    private CardStatus status;
    private String cvvHash;
    private String expiryDate;


    private BigDecimal dailyLimit;
    private BigDecimal monthlyLimit;
    private BigDecimal perTransactionLimit;
    private BigDecimal usedDailyAmount;
    private BigDecimal usedMonthlyAmount;
    private BigDecimal remainingDailyLimit;
    private BigDecimal remainingMonthlyLimit;


    private BigDecimal creditLimit;
    private BigDecimal availableCredit;


    private boolean onlineTransactionsEnabled;
    private boolean internationalTransactionsEnabled;
    private boolean contactlessEnabled;
    private boolean atmWithdrawalEnabled;


    private BlockReason blockReason;
    private String blockRemarks;
    private LocalDateTime blockedAt;


    private LocalDateTime createdAt;
    private LocalDateTime activatedAt;
    private LocalDateTime lastUsedAt;
}




