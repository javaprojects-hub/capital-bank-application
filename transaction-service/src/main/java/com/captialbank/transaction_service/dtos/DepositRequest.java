package com.captialbank.transaction_service.dtos;

import java.math.BigDecimal;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DepositRequest {

    private String transactionId;
    private String accountNumber;
    private BigDecimal amount;
}
