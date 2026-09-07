package com.captialbank.transaction_service.dtos;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class AccountResponse {

    private String accountNumber;
    private String accountType;
    private String accountStatus;
    private BigDecimal balance;
    private BigDecimal availableBalance;
    private String currency;
    private LocalDateTime openedAt;
    private LocalDateTime closedAt;
    private String ifscCode;
    private String branchCode;
    private BigDecimal dailyWithdrawalLimit;
    private BigDecimal minimumBalance;
    private LocalDateTime createdAt;
}
