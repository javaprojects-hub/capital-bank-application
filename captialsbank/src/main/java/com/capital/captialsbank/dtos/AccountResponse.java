package com.capital.captialsbank.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Component
@Data
@AllArgsConstructor
@NoArgsConstructor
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
