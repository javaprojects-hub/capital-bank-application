package com.captialbank.transaction_service.dtos;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class WithdrawRequest {
    private String accountNumber;
    private BigDecimal withdrawAmount;
    private String transactionId;
}
