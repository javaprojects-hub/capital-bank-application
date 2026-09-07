package com.capitals.bank.cards_service.dtos;

import lombok.Data;

@Data
public class UpdateControlsRequest {

    private Boolean onlineTransactionsEnabled;
    private Boolean internationalTransactionsEnabled;
    private Boolean contactlessEnabled;
    private Boolean atmWithdrawalEnabled;

}
