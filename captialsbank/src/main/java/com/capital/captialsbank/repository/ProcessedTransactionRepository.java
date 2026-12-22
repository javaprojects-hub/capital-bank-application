package com.capital.captialsbank.repository;

import com.capital.captialsbank.model.ProcessedTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProcessedTransactionRepository
        extends JpaRepository<ProcessedTransaction, Long> {

    boolean existsByTransactionId(String transactionId);
}
