package com.capitals.bank.cards_service.controller;

import com.capitals.bank.cards_service.dtos.*;
import com.capitals.bank.cards_service.service.ICardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/v1/cards")
@AllArgsConstructor
@Slf4j
@Tag(name = "Card API" , description = "Debit & Credit Card Lifecycle Management")
public class CardController {

    private final ICardService cardService;
    private final CardLimitDetails cardLimitDetails;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            description = "Issues a VISA/Mastercard/RuPay/AMEX debit or credit card. " +
                    "Card number and CVV are generated automatically. " +
                    "Card starts in PENDING_ACTIVATION state."
    )
    public ApiResponse<CardResponse> issueCard(@Valid @RequestBody IssueCardRequest request) {

       CardResponse cardResponse = cardService.issueCard(request);

       if (cardResponse == null) {
           return ApiResponse.failure(" card response is null");
       }
        return ApiResponse.success(cardResponse,"Card issued successfully");
    }

    @GetMapping("/{cardNumber}/cardNumber")
    @Operation(summary = "Get card details")
    public ApiResponse<CardResponse> getCardDetails(@PathVariable String cardNumber) {
        return ApiResponse.success(cardService.getCardDetails(cardNumber),"Card details fetched");
    }

    @GetMapping("/{cardId}")
    @Operation(summary = "Get card details")
    public ApiResponse<CardResponse> getCard(@PathVariable Long cardId) {
        return ApiResponse.success(cardService.getCardById(cardId),"Card details fetched");
    }

    @GetMapping("/account/{accountId}")
    @Operation(summary = "Get all cards for an account",
            description = "Returns a summary list (masked card number, type, status) for all cards under an account.")
    public ApiResponse<List<CardSummaryResponse>> getCardsByAccount(@PathVariable Long accountId) {
        return ApiResponse.success( cardService.getCardsByAccountId(accountId),"Cards fetched");
    }

    @PatchMapping("/{cardId}/activate")
    @Operation(summary = "Activate card",
            description = "Customer activates a new card by providing the CVV printed on the card and setting a 4-digit PIN.")
    public ApiResponse<CardResponse> activateCard(@PathVariable Long cardId,
                                                  @Valid @RequestBody ActivateCardRequest request) {
        return ApiResponse.success(cardService.activateCard(cardId, request),"Card activated successfully");
    }

    @PatchMapping("/{cardId}/block")
    @Operation(summary = "Block card",
            description = "Block a card immediately. Provide reason: USER_REQUEST, REPORTED_LOST, REPORTED_STOLEN, etc.")
    public ApiResponse<CardResponse> blockCard(@PathVariable Long cardId,
                                               @Valid @RequestBody CardBlockRequest request) {
        return ApiResponse.success(cardService.blockCard(cardId, request),"Card blocked successfully");
    }

    @PatchMapping("/{cardId}/unblock")
    @Operation(summary = "Unblock card",
            description = "Unblocks a card blocked by USER_REQUEST or MULTIPLE_PIN_FAILURES. Lost/stolen cards cannot be unblocked.")
    public ApiResponse<CardResponse> unblockCard(@PathVariable Long cardId) {
        return ApiResponse.success(cardService.unblockCard(cardId),"Card unblocked successfully");
    }

    @PatchMapping("/{cardId}/cancel")
    @Operation(summary = "Cancel card permanently",
            description = "Permanently cancels a card. This action cannot be undone.")
    public ApiResponse<CardResponse> cancelCard(@PathVariable Long cardId) {
        return ApiResponse.success(cardService.cancelCard(cardId),"Card cancelled");
    }

    @PatchMapping("/{cardId}/controls")
    @Operation(summary = "Update card controls",
            description = "Toggle features: online payments, international transactions, contactless, ATM withdrawals.")
    public ApiResponse<CardResponse> updateControls(@PathVariable Long cardId,
                                                    @Valid @RequestBody UpdateControlsRequest request) {
        return ApiResponse.success(cardService.updateControls(cardId, request),"Card controls updated");
    }

    @PatchMapping("/{cardId}/pin")
    @Operation(summary = "Change PIN",
            description = "Change card PIN by providing current PIN for verification. New PIN must differ from current.")
    public ApiResponse<Void> changePin(@PathVariable Long cardId,
                                       @Valid @RequestBody ChangePinRequest request) {
        cardService.changePin(cardId, request);
        return ApiResponse.success(null,"PIN changed successfully");
    }

    @PostMapping("/transactions")
    @Operation(summary = "Process a card transaction",
            description = "Authorizes a card transaction. Checks PIN, feature flags, per-txn/daily/monthly limits, and credit availability.")
    public ApiResponse<CardTransactionResponse> processTransaction(@Valid @RequestBody CardTransactionRequest request) {
        return ApiResponse.success(cardService.processTransaction(request),"Transaction processed");
    }

    @PatchMapping("/{cardId}/reset-pin")
    @Operation(summary = "Reset PIN",
            description = "Reset card PIN by providing current PIN for verification. New PIN must differ from current.")
    public ApiResponse<String> resetPin(@PathVariable Long cardId,
                                       @Valid @RequestBody PinResetRequest request) {
        return ApiResponse.success(cardService.resetPin(cardId, request),"PIN reset successfully");
    }

    @GetMapping("/limits")
    @Operation(summary = "Get card limits")
    public ApiResponse<CardLimitDetails> getCardLimits() {

        return ApiResponse.success(cardLimitDetails,"Card limits fetched");
    }

}
