package com.capitals.bank.cards_service.service;

import com.capitals.bank.cards_service.dtos.*;


import java.util.List;

public interface ICardService {

    CardResponse issueCard(IssueCardRequest request);
    CardResponse activateCard(Long cardId, ActivateCardRequest request);

    CardResponse blockCard(Long cardId, CardBlockRequest cardBlockRequest);
    CardResponse unblockCard(Long cardId);

    CardResponse cancelCard(Long cardId);
     CardResponse updateLimits(Long cardId, UpdateLimitRequest updateLimitRequest);
     CardResponse updateControls(Long cardId, UpdateControlsRequest updateControlsRequest);
     void changePin(Long cardId, ChangePinRequest changePinRequest);
     CardTransactionResponse processTransaction(CardTransactionRequest request);
     CardResponse getCardById(Long cardId);
     List<CardSummaryResponse> getCardsByAccountId(Long accountId);
      CardResponse getCardDetails(String cardNumber);
      String resetPin(Long cardId, PinResetRequest request);

}
