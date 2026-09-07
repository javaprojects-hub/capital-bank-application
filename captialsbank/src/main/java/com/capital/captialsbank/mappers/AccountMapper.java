package com.capital.captialsbank.mappers;

import com.capital.captialsbank.constants.AccountStatus;
import com.capital.captialsbank.constants.AccountType;
import com.capital.captialsbank.dtos.AccountRequest;
import com.capital.captialsbank.dtos.AccountResponse;
import com.capital.captialsbank.model.Account;
import com.capital.captialsbank.model.User;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Component
public class AccountMapper {

    public static AccountResponse mapsToResponse(Account account) {
        if (account == null) {
            return null;
        }

        return new AccountResponse(
                account.getAccountNumber(),
                account.getAccountType() != null ? account.getAccountType().name() : null,
                account.getAccountStatus() != null ? account.getAccountStatus().name() : null,
                account.getBalance(),
                account.getAvailableBalance(),
                account.getCurrency(),
                account.getOpenedAt(),
                account.getClosedAt(),
                account.getIfscCode(),
                account.getBranchCode(),
                account.getDailyWithdrawalLimit(),
                account.getMinimumBalance(),
                account.getCreatedAt()
        );
    }

    public static Account mapsToEntity(AccountRequest accountRequest, User user) {
        if (accountRequest == null) {
            return null;
        }

        Account account = new Account();
        account.setUser(user);
        account.setAccountNumber(generateAccountNumber());
        if (accountRequest.getAccountType() != null) {
            account.setAccountType(AccountType.valueOf(accountRequest.getAccountType().toUpperCase()));
        } else {
            account.setAccountType(AccountType.SAVINGS);
        }
        account.setAccountStatus(AccountStatus.ACTIVE);
        account.setBalance(accountRequest.getInitialDeposit() != null ? accountRequest.getInitialDeposit() : BigDecimal.ZERO);
        account.setAvailableBalance(accountRequest.getInitialDeposit() != null ? accountRequest.getInitialDeposit() : BigDecimal.ZERO);
        account.setCurrency(accountRequest.getCurrency() != null ? accountRequest.getCurrency() : "INR");
        account.setOpenedAt(LocalDateTime.now());
        account.setDailyWithdrawalLimit(accountRequest.getDailyWithdrawalLimit() != null ? accountRequest.getDailyWithdrawalLimit() : new BigDecimal("50000"));
        account.setMinimumBalance(accountRequest.getMinimumBalance() != null ? accountRequest.getMinimumBalance() : new BigDecimal("1000"));
        account.setIfscCode("BANK0000001");
        account.setBranchCode("BR001");

        return account;
    }

    public static void updateEntityFromRequest(AccountRequest accountRequest, Account account) {
        if (accountRequest == null || account == null) {
            return;
        }

        if (accountRequest.getDailyWithdrawalLimit() != null) {
            account.setDailyWithdrawalLimit(accountRequest.getDailyWithdrawalLimit());
        }
        if (accountRequest.getMinimumBalance() != null) {
            account.setMinimumBalance(accountRequest.getMinimumBalance());
        }
    }

    private static String generateAccountNumber() {
        long timestamp = System.currentTimeMillis();
        long random = (long) (Math.random() * 10000);
        return String.format("%014d", timestamp + random);
    }
}
