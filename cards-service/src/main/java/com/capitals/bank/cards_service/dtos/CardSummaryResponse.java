package com.capitals.bank.cards_service.dtos;

import com.capitals.bank.cards_service.enums.CardNetwork;
import com.capitals.bank.cards_service.enums.CardStatus;
import com.capitals.bank.cards_service.enums.CardType;
import lombok.Data;

@Data
public class CardSummaryResponse {
    private Long id;
    private String maskedCardNumber;
    private String last4Digits;
    private CardType cardType;
    private CardNetwork network;
    private CardStatus status;
    private String expiryDate;
    private String cardHolderName;
}
