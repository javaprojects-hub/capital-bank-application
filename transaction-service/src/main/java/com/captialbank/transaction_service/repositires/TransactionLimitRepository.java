package com.captialbank.transaction_service.repositires;

import com.captialbank.transaction_service.constants.TransactionType;
import com.captialbank.transaction_service.dtos.AccountType;
import com.captialbank.transaction_service.entity.TransactionLimit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TransactionLimitRepository extends JpaRepository<TransactionLimit, Long> {

    Optional<TransactionLimit>
    findByAccountTypeAndTransactionTypeAndActiveTrue(
            AccountType accountType,
            TransactionType transactionType
    );

    boolean existsByAccountTypeAndTransactionType(
            AccountType accountType,
            TransactionType transactionType
    );
}
