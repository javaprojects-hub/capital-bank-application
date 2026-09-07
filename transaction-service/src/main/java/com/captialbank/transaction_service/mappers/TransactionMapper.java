package com.captialbank.transaction_service.mappers;

import com.captialbank.transaction_service.dtos.TransactionRequest;
import com.captialbank.transaction_service.dtos.TransactionResponse;
import com.captialbank.transaction_service.entity.Transaction;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Component("transactionMapper")
public class TransactionMapper {

    public static TransactionResponse toResponse(Transaction transaction) {

        if (Objects.isNull(transaction)) {
            throw new IllegalArgumentException(" Transaction request cannot be null or empty");
        }
        TransactionResponse transactionResponse = TransactionResponse.builder()
                .transactionReferenceId(transaction.getTransactionReferenceId())
                .requestId(transaction.getRequestId())
                .accountNumber(transaction.getAccountNumber())
                .receivedAmount(transaction.getBalanceAfter().subtract(transaction.getBalanceBefore()))
                .currency(transaction.getCurrency())
                .transactionType(transaction.getTransactionType())
                .status(transaction.getStatus())
                .transactionDate(transaction.getTransactionDate())
                .build();

        return transactionResponse;
    }

    public static Transaction toEntity(TransactionRequest transactionRequest) {

        if(transactionRequest == null) {
            throw new IllegalArgumentException(" Transaction request cannot be null or empty");
        }

        Transaction transaction = new Transaction();
        transaction.setRequestId(transactionRequest.getRequestId());
        transaction.setAccountNumber(transactionRequest.getAccountNumber());
        transaction.setAmount(transactionRequest.getAmount());
        transaction.setCurrency(transactionRequest.getCurrency());
        if(transactionRequest.getTransactionType()!=null) {
            transaction.setTransactionType(transactionRequest.getTransactionType());
        }
        return transaction;
    }
}
