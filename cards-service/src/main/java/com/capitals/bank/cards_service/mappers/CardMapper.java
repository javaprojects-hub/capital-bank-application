package com.capitals.bank.cards_service.mappers;

import com.capitals.bank.cards_service.dtos.CardResponse;
import com.capitals.bank.cards_service.dtos.CardSummaryResponse;
import com.capitals.bank.cards_service.dtos.CardTransactionResponse;
import com.capitals.bank.cards_service.dtos.IssueCardRequest;
import com.capitals.bank.cards_service.entity.Card;
import com.capitals.bank.cards_service.entity.CardTransaction;
import com.capitals.bank.cards_service.enums.CardStatus;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Component
public class CardMapper {

    private static final DateTimeFormatter EXPIRY_DATE_FORMATTER = DateTimeFormatter.ofPattern("MM/yy");

    public CardResponse toResponse(Card card) {
        if (card == null) {
            return null;
        }

        return CardResponse.builder()
                .id(card.getCardId())
                .maskedCardNumber(maskCardNumber(card.getCardNumber()))
                .last4Digits(extractLast4Digits(card.getCardNumber()))
                .accountId(card.getAccountId())
                .customerId(card.getCustomerId())
                .cardHolderName(card.getCardHolderName())
                .cardType(card.getCardType())
                .network(card.getNetwork())
                .status(card.getStatus())
                .cvvHash(card.getCvvHash())
                .expiryDate(card.getExpiryDate() != null ? card.getExpiryDate().format(EXPIRY_DATE_FORMATTER) : null)
                .dailyLimit(card.getDailyLimit())
                .monthlyLimit(card.getMonthlyLimit())
                .perTransactionLimit(card.getPerTransactionLimit())
                .usedDailyAmount(card.getUsedDailyAmount())
                .usedMonthlyAmount(card.getUsedMonthlyAmount())
                .remainingDailyLimit(card.getDailyLimit().subtract(card.getUsedDailyAmount()))
                .remainingMonthlyLimit(card.getMonthlyLimit().subtract(card.getUsedMonthlyAmount()))
                .creditLimit(card.getCreditLimit())
                .availableCredit(card.getAvailableCredit())
                .onlineTransactionsEnabled(card.isOnlineTransactionsEnabled())
                .internationalTransactionsEnabled(card.isInternationalTransactionsEnabled())
                .contactlessEnabled(card.isContactlessEnabled())
                .atmWithdrawalEnabled(card.isAtmWithdrawalEnabled())
                .blockReason(card.getBlockReason())
                .blockRemarks(card.getBlockRemarks())
                .blockedAt(card.getBlockedAt())
                .createdAt(card.getCreatedAt())
                .activatedAt(card.getActivatedAt())
                .lastUsedAt(card.getLastUsedAt())
                .build();
    }

    public CardSummaryResponse toSummaryResponse(Card card) {
        if (card == null) {
            return null;
        }

        CardSummaryResponse summary = new CardSummaryResponse();
        summary.setId(card.getCardId());
        summary.setMaskedCardNumber(maskCardNumber(card.getCardNumber()));
        summary.setLast4Digits(extractLast4Digits(card.getCardNumber()));
        summary.setCardType(card.getCardType());
        summary.setNetwork(card.getNetwork());
        summary.setStatus(card.getStatus());
        summary.setExpiryDate(card.getExpiryDate() != null ? card.getExpiryDate().format(EXPIRY_DATE_FORMATTER) : null);
        summary.setCardHolderName(card.getCardHolderName());

        return summary;
    }

    public Card toEntity(IssueCardRequest request, String cardNumber, String cvvHash, String pinHash) {
        if (request == null) {
            return null;
        }

        return Card.builder()
                .cardNumber(cardNumber)
                .accountId(request.getAccountId())
                .customerId(request.getCustomerId())
                .cardHolderName(request.getCardHolderName())
                .cardType(request.getCardType())
                .network(request.getCardNetwork())
                .status(CardStatus.INACTIVE)
                .expiryDate(LocalDate.now().plusYears(5))
                .cvvHash(cvvHash)
                .pinHash(pinHash)
                .dailyLimit(request.getDailyLimit())
                .monthlyLimit(request.getMonthlyLimit())
                .perTransactionLimit(request.getPerTransactionLimit())
                .creditLimit(request.getCreditLimit())
                .availableCredit(request.getCreditLimit())
                .build();
    }

    public CardTransactionResponse toTransactionResponse(CardTransaction txn, String maskedCardNumber) {
        return CardTransactionResponse.builder()
                .id(txn.getId())
                .cardId(txn.getCardId())
                .accountId(txn.getAccountId())
                .maskedCardNumber(maskedCardNumber)
                .amount(txn.getAmount())
                .currency(txn.getCurrency())
                .merchantName(txn.getMerchantName())
                .merchantCategory(txn.getMerchantCategory())
                .transactionType(txn.getTransactionType())
                .status(txn.getStatus())
                .declineReason(txn.getDeclineReason())
                .referenceNumber(txn.getReferenceNumber())
                .isInternational(txn.isInternational())
                .isContactless(txn.isContactless())
                .createdAt(txn.getCreatedAt())
                .build();
    }

    private String maskCardNumber(String cardNumber) {
        if (cardNumber == null || cardNumber.length() < 12) {
            return cardNumber;
        }
        return "**** **** **** " + cardNumber.substring(cardNumber.length() - 4);
    }

    private String extractLast4Digits(String cardNumber) {
        if (cardNumber == null || cardNumber.length() < 4) {
            return cardNumber;
        }
        return cardNumber.substring(cardNumber.length() - 4);
    }
}
