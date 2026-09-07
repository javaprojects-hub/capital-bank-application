package com.capital.captialsbank.dtos;

import  lombok.Data;

import java.math.BigDecimal;

@Data
public class DepositRequest {

    private String transactionId;
    private String accountNumber;
    private BigDecimal amount;
}
