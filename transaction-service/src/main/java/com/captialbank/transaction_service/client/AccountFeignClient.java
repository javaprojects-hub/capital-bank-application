package com.captialbank.transaction_service.client;

import com.captialbank.transaction_service.config.FeignConfig;
import com.captialbank.transaction_service.controller.ApiResponse;
import com.captialbank.transaction_service.dtos.DepositRequest;
import com.captialbank.transaction_service.dtos.UserResponse;
import com.captialbank.transaction_service.dtos.WithdrawRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@FeignClient(
            name = "capitals-bank",
            url = "${account.service.url}",
         fallback = FallBackClient.class,
        configuration = FeignConfig.class
)
    public interface AccountFeignClient {

        @GetMapping("/api/v1/accounts/info/{accountNumber}")
        ApiResponse<UserResponse>
        getAccountByAccountNumber(
                @PathVariable String accountNumber
        );


    @PostMapping("/api/v1/accounts/deposit")
    public ApiResponse<?> depositAmount(@RequestParam String accountNumber, @RequestBody DepositRequest amount);

    @PostMapping("/api/v1/accounts/withdraw")
    public ApiResponse<?> withdrawAmount(@RequestParam String accountNumber, @RequestBody WithdrawRequest withdrawRequest);
    }

