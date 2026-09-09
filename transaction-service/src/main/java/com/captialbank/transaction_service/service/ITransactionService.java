package com.captialbank.transaction_service.service;

import com.captialbank.transaction_service.dtos.*;

import java.util.List;

public interface ITransactionService {

    TransactionResponse deposit(TransactionRequest transactionRequest);
    TransactionResponse withdraw(TransactionRequest transactionRequest);
    void createTransactionLimit(TransactionLimitRequest transactionLimitRequest);
    TransferResponse transfer(TransferRequest transferRequest);

    TransactionResponse getTransactionByReferenceId(String referenceId);
    byte[] generateStatement(StatementRequest statementRequest);
    void getAllTransactionsByTypeAndAccount();

    List<TransactionHistory> getTransactionHistoryByAccountNumber(String accountNumber);
}
