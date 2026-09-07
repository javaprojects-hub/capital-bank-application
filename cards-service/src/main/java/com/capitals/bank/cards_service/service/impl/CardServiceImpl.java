package com.capitals.bank.cards_service.service.impl;

import com.capitals.bank.cards_service.dtos.*;
import com.capitals.bank.cards_service.entity.Card;
import com.capitals.bank.cards_service.entity.CardTransaction;
import com.capitals.bank.cards_service.enums.BlockReason;
import com.capitals.bank.cards_service.enums.CardNetwork;
import com.capitals.bank.cards_service.enums.CardStatus;
import com.capitals.bank.cards_service.enums.CardType;
import com.capitals.bank.cards_service.exception.CardException;
import com.capitals.bank.cards_service.exception.CardNotFoundException;
import com.capitals.bank.cards_service.mappers.CardMapper;
import com.capitals.bank.cards_service.repositories.CardRepository;
import com.capitals.bank.cards_service.repositories.CardTransactionRepository;
import com.capitals.bank.cards_service.service.ICardService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class CardServiceImpl implements ICardService {

    private static final int MAX_WRONG_PIN_ATTEMPTS = 3;
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final CardRepository cardRepository;
    private final CardTransactionRepository cardTransactionRepository;
    private final CardMapper cardMapper;
    private final PasswordEncoder passwordEncoder;


    @Override
    public CardResponse issueCard(IssueCardRequest request) {

        log.info("Issuing {} {} card for accountId={}", request.getCardNetwork(), request.getCardType(), request.getAccountId());

        validateIssueRequest(request);

        String rawNumber = generateCardNumber(request.getCardNetwork());
        String rawCvv = generateCvv(request.getCardNetwork());

        Card card = Card.builder()
                .cardNumber(rawNumber)
                .accountId(request.getAccountId())
                .customerId(request.getCustomerId())
                .cardHolderName(request.getCardHolderName().toUpperCase().trim())
                .cardType(request.getCardType())
                .network(request.getCardNetwork())
                .status(CardStatus.PENDING_ACTIVATION)
                .expiryDate(LocalDate.now().plusYears(5))
                .cvvHash(passwordEncoder.encode(rawCvv))
                .pinHash("")
                .dailyLimit(request.getDailyLimit())
                .monthlyLimit(request.getMonthlyLimit())
                .perTransactionLimit(request.getPerTransactionLimit())
                .creditLimit(request.getCreditLimit())
                .availableCredit(request.getCreditLimit())
                .build();

        Card savedCard = cardRepository.save(card);

        log.info("Card issued successfully with cardId={}", savedCard.getCardId());
        CardResponse cardResponse = cardMapper.toResponse(savedCard);
        cardResponse.setCvvHash(rawCvv);
        cardResponse.setLast4Digits(last4(rawNumber));
        return cardResponse;
    }

    @Override
    public CardResponse activateCard(Long cardId,  ActivateCardRequest request) {

        Card card = findCard(cardId);

        if (card.getStatus() != CardStatus.PENDING_ACTIVATION) {
            throw new CardException("Card is not in PENDING_ACTIVATION state. Current status: " + card.getStatus(),
                    HttpStatus.BAD_REQUEST);
        }

        if (isExpired(card)) {
            throw new CardException("Card is already expired and card is cannot be activated", HttpStatus.BAD_REQUEST);
        }
        if (!passwordEncoder.matches(request.getCvv(), card.getCvvHash())) {

            log.info("Does 5094 match? {}", passwordEncoder.matches("5094", card.getCvvHash()));
            log.info("Does 123 match? {}", passwordEncoder.matches("123", card.getCvvHash()));
            log.info("Does 456 match? {}", passwordEncoder.matches("456", card.getCvvHash()));

            throw new CardException("Invalid CVV. Please check the CVV printed on your card.",
                    HttpStatus.BAD_REQUEST);
        }
        if (request.getPin() == null || !request.getPin().matches("\\d{4}")) {
            throw new CardException(
                    "PIN must be exactly 4 digits.",
                    HttpStatus.BAD_REQUEST);
        }

        card.setPinHash(passwordEncoder.encode(request.getPin()));
        card.setStatus(CardStatus.ACTIVE);
        card.setActivatedAt(LocalDateTime.now());

        log.info("Card activated: id={}", cardId);
        return cardMapper.toResponse(cardRepository.save(card));
    }

    @Override
    public CardResponse blockCard(Long cardId, CardBlockRequest request) {
        Card card = findCard(cardId);

        if (card.getStatus() == CardStatus.CANCELLED) {
            throw new CardException("Cannot block a cancelled card.", HttpStatus.BAD_REQUEST);
        }
        if (card.getStatus() == CardStatus.BLOCKED) {
            throw new CardException("Card is already blocked. Reason: " + card.getBlockReason(), HttpStatus.BAD_REQUEST);
        }

        card.setStatus(CardStatus.BLOCKED);
        card.setBlockReason(request.getBlockReason());
        card.setBlockRemarks(request.getBlockRemarks());
        card.setBlockedAt(LocalDateTime.now());

        log.warn("Card blocked: id={}, reason={}", cardId, request.getBlockReason());
        return cardMapper.toResponse(cardRepository.save(card));
    }

    @Override
    public CardResponse unblockCard(Long cardId) {

        Card card = findCard(cardId);

        if (card.getStatus() != CardStatus.BLOCKED) {
            throw new CardException("Card is not blocked. Current status: " + card.getStatus(),
                    HttpStatus.BAD_REQUEST);
        }
        if (isExpired(card)) {
            throw new IllegalStateException("Expired card cannot be unblocked. Please request a new card.");
        }
        // Lost/stolen cards must be replaced, not unblocked
        if (card.getBlockReason() == BlockReason.REPORTED_LOST
                || card.getBlockReason() == BlockReason.REPORTED_STOLEN) {
            throw new CardException(
                    "Lost or stolen cards cannot be unblocked. Please request a replacement card.",
                    HttpStatus.BAD_REQUEST);
        }

        card.setStatus(CardStatus.ACTIVE);
        card.setBlockReason(null);
        card.setBlockRemarks(null);
        card.setBlockedAt(null);

        log.info("Card unblocked: id={}", cardId);
        return cardMapper.toResponse(cardRepository.save(card));

    }

    @Override
    public CardResponse cancelCard(Long cardId) {

        Card card = findCard(cardId);

        if (card.getStatus() == CardStatus.CANCELLED) {
            throw new CardException("Card is already cancelled.",
                    HttpStatus.BAD_REQUEST);
        }

        card.setStatus(CardStatus.CANCELLED);
        card.setBlockReason(null);
        card.setBlockedAt(null);

        log.info("Card cancelled: id={}", cardId);
        return cardMapper.toResponse(cardRepository.save(card));
    }

    @Override
    public CardResponse updateLimits(Long cardId, UpdateLimitRequest updateLimitRequest) {

       Card card = requireActiveCard(cardId);
        if (updateLimitRequest.getPerTransactionLimit().compareTo(updateLimitRequest.getDailyLimit()) > 0) {
            throw new CardException("Per-transaction limit cannot exceed daily limit.", HttpStatus.BAD_REQUEST);
        }
        // dailyLimit must not exceed monthlyLimit
        if (updateLimitRequest.getDailyLimit().compareTo(updateLimitRequest.getMonthlyLimit()) > 0) {
            throw new CardException("Daily limit cannot exceed monthly limit.", HttpStatus.BAD_REQUEST);
        }

        card.setDailyLimit(updateLimitRequest.getDailyLimit());
        card.setMonthlyLimit(updateLimitRequest.getMonthlyLimit());
        card.setPerTransactionLimit(updateLimitRequest.getPerTransactionLimit());

        log.info("Limits updated: id={}", cardId);
        return cardMapper.toResponse(cardRepository.save(card));
    }

    @Override
    public CardResponse updateControls(Long cardId, UpdateControlsRequest updateControlsRequest) {

        Card card = requireActiveCard(cardId);

        if (updateControlsRequest.getOnlineTransactionsEnabled() != null)
            card.setOnlineTransactionsEnabled(updateControlsRequest.getOnlineTransactionsEnabled());

        if (updateControlsRequest.getInternationalTransactionsEnabled() != null)
            card.setInternationalTransactionsEnabled(updateControlsRequest.getInternationalTransactionsEnabled());
        if (updateControlsRequest.getContactlessEnabled() != null)
            card.setContactlessEnabled(updateControlsRequest.getContactlessEnabled());
        if (updateControlsRequest.getAtmWithdrawalEnabled() != null)
            card.setAtmWithdrawalEnabled(updateControlsRequest.getAtmWithdrawalEnabled());

        log.info("Controls updated: id={}", cardId);
        return cardMapper.toResponse(cardRepository.save(card));
    }

    @Override
    public void changePin(Long cardId, ChangePinRequest changePinRequest) {

        Card card = findCard(cardId);

        if (card.getStatus() == CardStatus.CANCELLED || card.getStatus() == CardStatus.EXPIRED) {
            throw new IllegalStateException("Card is cancelled, cannot change PIN");
        }
        if (!changePinRequest.getNewPin().equals(changePinRequest.getConfirmNewPin())) {
            throw new IllegalStateException("New PIN and Confirm PIN do not match.");
        }
        if (!passwordEncoder.matches(changePinRequest.getCurrentPin(), card.getPinHash())) {
            throw new IllegalStateException("Current PIN is incorrect.");
        }
        if (passwordEncoder.matches(changePinRequest.getNewPin(), card.getPinHash())) {
            throw new IllegalStateException("New PIN must be different from the current PIN.");
        }

        card.setPinHash(passwordEncoder.encode(changePinRequest.getNewPin()));
        card.setWrongPinAttempts(0); // reset attempts on successful PIN change
        cardRepository.save(card);

        log.info("PIN changed: id={}", cardId);
    }

    @Override
    public CardTransactionResponse processTransaction(CardTransactionRequest request) {
        Card card            = findCard(request.getCardId());
        String declineReason = authorizeTransaction(card, request);

        boolean approved = declineReason == null;
        String referenceNumber = generateReferenceNumber();

        CardTransaction txn = CardTransaction.builder()
                .cardId(card.getCardId())
                .accountId(card.getAccountId())
                .amount(request.getAmount())
                .currency(request.getCurrency())
                .merchantName(request.getMerchantName())
                .merchantCategory(request.getMerchantCategory())
                .transactionType(request.getTransactionType())
                .status(approved ? "APPROVED" : "DECLINED")
                .declineReason(declineReason)
                .referenceNumber(referenceNumber)
                .isInternational(request.isInternational())
                .isContactless(request.isContactless())
                .build();

       CardTransaction savedCardTransaction = cardTransactionRepository.save(txn);

        if (approved) {
            card.setUsedDailyAmount(card.getUsedDailyAmount().add(request.getAmount()));
            card.setUsedMonthlyAmount(card.getUsedMonthlyAmount().add(request.getAmount()));
            card.setLastUsedAt(LocalDateTime.now());
            if (card.getCardType() == CardType.CREDIT && card.getAvailableCredit() != null) {
                card.setAvailableCredit(card.getAvailableCredit().subtract(request.getAmount()));
            }
            card.setWrongPinAttempts(0); // reset on successful txn
            cardRepository.save(card);
            log.info("Transaction APPROVED: ref={}, amount={} {}", referenceNumber, request.getAmount(), request.getCurrency());
        } else {
            log.warn("Transaction DECLINED: ref={}, reason={}", referenceNumber, declineReason);
        }

        return cardMapper.toTransactionResponse(savedCardTransaction, "**** **** **** " + last4(card.getCardNumber()));

    }


    @Override
    public CardResponse getCardById(Long cardId) {
        Card card = findCard(cardId);
        return cardMapper.toResponse(card);
    }

    @Override
    public List<CardSummaryResponse> getCardsByAccountId(Long accountId) {
        return  cardRepository.findByAccountId(accountId)
                .stream()
                .map(cardMapper::toSummaryResponse)
                .collect(Collectors.toList());

    }

    @Override
    public CardResponse getCardDetails(String cardNumber) {

        Card card = cardRepository.findByCardNumber(cardNumber)
                .orElseThrow(
                        () -> {
                            throw new IllegalArgumentException("cardNumber cannot be null");
                        });
        return cardMapper.toResponse(card);
    }

    @Override
    public String resetPin(Long cardId, PinResetRequest request) {

        Card card = findCard(cardId);

        card.setPinHash(passwordEncoder.encode(request.getNewPin()));
        cardRepository.save(card);

        return "Pin reset successfully";
    }


    /**
     * Generates a Luhn-valid card number with the correct IIN/BIN prefix per network.
     * <p>
     * VISA        → starts with 4           (16 digits)
     * MASTERCARD  → starts with 51–55       (16 digits)
     * RUPAY       → starts with 60          (16 digits)
     * AMEX        → starts with 34 or 37    (15 digits)
     */


    private String generateCardNumber(CardNetwork network) {

        String prefix = switch (network) {
            case VISA -> "4";
            case MASTERCARD -> "5" + (1 + SECURE_RANDOM.nextInt(5));
            case RUPAY -> "60";
            case AMEX -> SECURE_RANDOM.nextBoolean() ? "34" : "37";
        };

        int totalLength = (network == CardNetwork.AMEX) ? 15 : 16;
        StringBuilder number = new StringBuilder(prefix);

        while (number.length() < totalLength - 1) {
            number.append(SECURE_RANDOM.nextInt(10));
        }
        number.append(luhnCheckDigit(number.toString()));

        return number.toString();
    }

    private String last4(String cardNumber) {
        if (cardNumber == null || cardNumber.length() < 4) return "****";
        return cardNumber.substring(cardNumber.length() - 4);
    }

    /*
     * PRIVATE — VALIDATION HELPER
     * */

    private void validateIssueRequest(IssueCardRequest request) {
        if (request.getCardType() == CardType.CREDIT && request.getCreditLimit() == null) {
            throw new CardException("Credit limit is required for CREDIT cards.", HttpStatus.BAD_REQUEST);
        }
        if (request.getPerTransactionLimit().compareTo(request.getDailyLimit()) > 0) {
            throw new CardException("Per-transaction limit cannot exceed daily limit.", HttpStatus.BAD_REQUEST);
        }
        if (request.getDailyLimit().compareTo(request.getMonthlyLimit()) > 0) {
            throw new CardException("Daily limit cannot exceed monthly limit.", HttpStatus.BAD_REQUEST);
        }
    }

    /**
     * Generates CVV — 4 digits for AMEX, 3 digits for all others.
     */
    private String generateCvv(CardNetwork network) {
        int digits = (network == CardNetwork.AMEX) ? 4 : 3;
        StringBuilder cvv = new StringBuilder();
        for (int i = 0; i < digits; i++) {
            cvv.append(SECURE_RANDOM.nextInt(10));
        }
        return cvv.toString();
    }

    private int luhnCheckDigit(String partialNumber) {
        int sum = 0;
        boolean alternate = true;
        for (int i = partialNumber.length() - 1; i >= 0; i--) {
            int n = partialNumber.charAt(i) - '0';
            if (alternate) {
                n *= 2;
                if (n > 9) n -= 9;
            }
            sum += n;
            alternate = !alternate;
        }
        return (10 - (sum % 10)) % 10;
    }

    private Card findCard(Long cardId) {
        return cardRepository.findById(cardId)
                .orElseThrow(() -> new CardNotFoundException(String.valueOf(cardId), HttpStatus.NOT_FOUND));
    }

    private Card requireActiveCard(Long cardId) {
        Card card = findCard(cardId);
        if (card.getStatus() != CardStatus.ACTIVE) {
            throw new CardException("Card is not active. Status: " + card.getStatus(),
                    HttpStatus.BAD_REQUEST);
        }
        if (isExpired(card)) {
            throw new CardException("Card is expired.", HttpStatus.BAD_REQUEST);
        }
        return card;
    }

    private String generateReferenceNumber() {
        return "REF" + System.currentTimeMillis() + SECURE_RANDOM.nextInt(9999);
    }

    private boolean isExpired(Card card) {
        return LocalDate.now().isAfter(card.getExpiryDate());
    }

    private String authorizeTransaction(Card card, CardTransactionRequest request) {

        // 1. Card status
        if (card.getStatus() != CardStatus.ACTIVE) {
            return "Card is not active. Status: " + card.getStatus();
        }
        if (isExpired(card)) {
            return "Card is expired.";
        }

        // 2. PIN verification with lockout
        if (!passwordEncoder.matches(request.getPin(), card.getPinHash())) {
            int attempts = card.getWrongPinAttempts() + 1;
            card.setWrongPinAttempts(attempts);
            if (attempts >= MAX_WRONG_PIN_ATTEMPTS) {
                card.setStatus(CardStatus.BLOCKED);
                card.setBlockReason(BlockReason.MULTIPLE_PIN_FAILURES);
                card.setBlockedAt(LocalDateTime.now());
                card.setBlockRemarks("Auto-blocked after " + MAX_WRONG_PIN_ATTEMPTS + " wrong PIN attempts");
                cardRepository.save(card);
                return "Card blocked due to " + MAX_WRONG_PIN_ATTEMPTS + " consecutive wrong PIN attempts.";
            }
            cardRepository.save(card);
            return "Invalid PIN. " + (MAX_WRONG_PIN_ATTEMPTS - attempts) + " attempt(s) remaining.";
        }

        // 3. Feature flags
        String txnType = request.getTransactionType().toUpperCase();
        if (request.isInternational() && !card.isInternationalTransactionsEnabled()) {
            return "International transactions are disabled on this card.";
        }
        if (request.isContactless() && !card.isContactlessEnabled()) {
            return "Contactless payments are disabled on this card.";
        }
        if ("ONLINE".equals(txnType) && !card.isOnlineTransactionsEnabled()) {
            return "Online transactions are disabled on this card.";
        }
        if ("ATM_WITHDRAWAL".equals(txnType) && !card.isAtmWithdrawalEnabled()) {
            return "ATM withdrawals are disabled on this card.";
        }

        // 4. Per-transaction limit
        if (request.getAmount().compareTo(card.getPerTransactionLimit()) > 0) {
            return "Amount exceeds per-transaction limit of " + card.getPerTransactionLimit();
        }

        // 5. Daily limit
        BigDecimal projectedDaily = card.getUsedDailyAmount().add(request.getAmount());
        if (projectedDaily.compareTo(card.getDailyLimit()) > 0) {
            BigDecimal remaining = card.getDailyLimit().subtract(card.getUsedDailyAmount());
            return "Daily limit exceeded. Remaining daily limit: " + remaining;
        }

        // 6. Monthly limit
        BigDecimal projectedMonthly = card.getUsedMonthlyAmount().add(request.getAmount());
        if (projectedMonthly.compareTo(card.getMonthlyLimit()) > 0) {
            BigDecimal remaining = card.getMonthlyLimit().subtract(card.getUsedMonthlyAmount());
            return "Monthly limit exceeded. Remaining monthly limit: " + remaining;
        }

        // 7. Credit limit (credit cards only)
        if (card.getCardType() == CardType.CREDIT && card.getAvailableCredit() != null) {
            if (request.getAmount().compareTo(card.getAvailableCredit()) > 0) {
                return "Insufficient credit. Available credit: " + card.getAvailableCredit();
            }
        }

        return null; 
    }



}
