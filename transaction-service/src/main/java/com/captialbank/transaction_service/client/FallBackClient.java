package com.captialbank.transaction_service.client;

import com.captialbank.transaction_service.controller.ApiResponse;
import com.captialbank.transaction_service.dtos.DepositRequest;
import com.captialbank.transaction_service.dtos.UserResponse;
import com.captialbank.transaction_service.dtos.WithdrawRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
public class FallBackClient implements AccountFeignClient {



    @Override
    public ApiResponse<UserResponse> getAccountByAccountNumber(String accountNumber) {

        UserResponse response =
                new UserResponse();

        response.getAccounts().stream().forEach(account -> {
            account.setAccountNumber(accountNumber);
            account.setAccountStatus("service is down");
        });
        response.setStatus("service is down");

        return ApiResponse.fallback(response, "Account Service Temporarily Unavailable");

    }

    @Override
    public ApiResponse<?> depositAmount(String accountNumber, DepositRequest amount) {
        UserResponse response =
                new UserResponse();

        response.getAccounts().stream().forEach(account -> {
            account.setAccountNumber(accountNumber);
            account.setAccountStatus("service is down");
        });
        response.setStatus("service is down");

        return ApiResponse.fallback(response, "Account Service Temporarily Unavailable");
    }

    @Override
    public ApiResponse<HttpStatus> withdrawAmount(String accountNumber, WithdrawRequest withdrawRequest) {

        return ApiResponse.fallback(HttpStatus.SERVICE_UNAVAILABLE, "Account Service Temporarily Unavailable, Please try again later");
    }
}
