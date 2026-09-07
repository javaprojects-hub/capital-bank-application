package com.capital.captialsbank.dtos;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class WithdrawRequest {
    private String accountNumber;
    private BigDecimal withdrawAmount;
    private String transactionId;
}
