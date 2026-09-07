package com.captialbank.transaction_service.controller;

import com.captialbank.transaction_service.dtos.TransactionLimitRequest;
import com.captialbank.transaction_service.service.ITransactionService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/transaction-limit")
@AllArgsConstructor
@Slf4j
public class TransactionLimitController {

    private final ITransactionService iTransactionService;

    @PostMapping
    public ResponseEntity<?> createTransactionLimit(@Valid @RequestBody TransactionLimitRequest transactionLimitRequest) {
        log.info("Creating transaction limit for account: {}", transactionLimitRequest.getAccountType());
        iTransactionService.createTransactionLimit(transactionLimitRequest);
        return new ResponseEntity<>("Transaction limit created successfully",HttpStatus.CREATED);
    }

}
