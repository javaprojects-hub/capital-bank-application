package com.captialbank.transaction_service.controller;


import com.captialbank.transaction_service.dtos.*;
import com.captialbank.transaction_service.service.ITransactionService;
import jakarta.validation.Valid;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(value = "/api/v1/transactions",
         produces = MediaType.APPLICATION_JSON_VALUE)

@Slf4j
public class TransactionController {

    private final ITransactionService iTransactionService;

    @Autowired
    private  Environment environment;

    @Autowired
    private ApplicationContactInfo applicationContactInfo;

    public TransactionController(ITransactionService iTransactionService) {
        this.iTransactionService = iTransactionService;
    }

    @PostMapping("/deposit")
    public ResponseEntity<ApiResponse<?>>  deposit(@Valid @RequestBody TransactionRequest transactionRequest) {
        TransactionResponse transactionResponse = iTransactionService.deposit(transactionRequest);
        if(transactionResponse != null) {
            return
                    new ResponseEntity<>( ApiResponse.success(transactionResponse, "Deposited amount sucessfully"),
            HttpStatus.CREATED);
        }
        return new
                ResponseEntity<>(ApiResponse.failure("Deposited failed due to some reasons, please try again after some time"),
                HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @PostMapping("/withdraw")
    public ResponseEntity<ApiResponse<?>> withdraw(@Valid @RequestBody TransactionRequest transactionRequest) {

       TransactionResponse transactionResponse = iTransactionService.withdraw(transactionRequest);
       if(transactionResponse != null) {
           return new ResponseEntity<>
                   (ApiResponse.success(transactionResponse, "Withdrawal amount sucessfully"), HttpStatus.CREATED);
       }
       return new ResponseEntity<>
               (ApiResponse.failure("Withdrawal failed due to some reasons, please try again after some time"),
                       HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @PostMapping("/transfers")
    public ResponseEntity<ApiResponse<?>> transfer( @Valid @RequestBody TransferRequest transferRequest) {
        TransferResponse transferResponse = iTransactionService.transfer(transferRequest);
        if(transferResponse == null) {
            return new ResponseEntity<>(
                    ApiResponse.failure("Transfer amount is failed due to some techincal issues, please try again for a while"),
                    HttpStatus.INTERNAL_SERVER_ERROR
            );
        }
        return new ResponseEntity<>(
                ApiResponse.success(transferResponse, "Transfer completed successfully"),
                HttpStatus.CREATED
        );
    }

    @PostMapping("/statement")
    public ResponseEntity<byte[]> generateStatement(@Valid @RequestBody StatementRequest statementRequest) {
        byte[] pdfStatement = iTransactionService.generateStatement(statementRequest);
        return ResponseEntity.ok()
                .header("Content-Disposition", "attachment; filename=statement.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdfStatement);
    }

    @GetMapping("/reference/{referenceId}")
    public ResponseEntity<ApiResponse<?>> getTransactionByReferenceId(@PathVariable String referenceId) {
        TransactionResponse transactionResponse = iTransactionService.getTransactionByReferenceId(referenceId);
        if(transactionResponse != null) {
            return new ResponseEntity<>(
                    ApiResponse.success(transactionResponse, "Transaction fetched successfully"),
                    HttpStatus.OK
            );
        }
        return new ResponseEntity<>(
                ApiResponse.failure("Transaction not found with reference id: " + referenceId),
                HttpStatus.NOT_FOUND
        );
    }



    @GetMapping("/history/{accountNumber}")
    public ResponseEntity<ApiResponse<List<TransactionHistory>>> getTransactionHistory(@PathVariable String accountNumber) {

       List<TransactionHistory> transactionHistoryList= iTransactionService.getTransactionHistoryByAccountNumber(accountNumber);
       return new ResponseEntity<>(
               ApiResponse.success(transactionHistoryList, "Transaction history fetched successfully"),
               HttpStatus.OK
       );
    }

   @GetMapping("/app-info")
   public String getVersion() {
       log.info(" fetching app information");
       String appName = environment.getProperty("app.name");
       String appVersion = environment.getProperty("app.version");
       return String.format("%s - %s", appName, appVersion);
   }

   @GetMapping("/contact-info")
   public ApiResponse<ApplicationContactInfo> getAppContactInfo() {

        log.info(" fetching app contact information");
        return ApiResponse.success(applicationContactInfo, "App contact information");
   }

}
