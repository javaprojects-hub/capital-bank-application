package com.captialbank.transaction_service.repositires;

import com.captialbank.transaction_service.constants.TransactionStatus;
import com.captialbank.transaction_service.constants.TransactionType;
import com.captialbank.transaction_service.dtos.TransactionHistory;
import com.captialbank.transaction_service.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    @Query("""
            SELECT COALESCE(SUM(t.amount), 0)
            FROM Transaction t
            WHERE t.accountNumber = :accountNumber
            AND t.transactionType = :transactionType
            AND DATE(t.transactionDate) = CURRENT_DATE
            """)
    BigDecimal getTodayTransactionTotal(@Param("accountNumber") String accountNumber,
                                        @Param("transactionType") TransactionType transactionType);

    boolean existsByRequestId(String requestId);

    Optional<Transaction> findByTransactionReferenceId(String referenceId);
    List<Transaction> findByAccountNumberAndTransactionDateBetween(String accountNumber,
                                                                   LocalDateTime startDate, LocalDateTime endDate);

    /*
    *  Fetch all transactions for a specific account number
    * */

    @Query("""
       SELECT t.accountNumber, COALESCE(SUM(t.amount), 0)
       FROM Transaction t
       WHERE t.status = :status
       GROUP BY t.accountNumber
       """)
    List<Object[]> getTotalAmountPerAccount(
            @Param("status") TransactionStatus status);



    /*
    * Get All Transactions happened in different type in each account with total amount
    * */


    @Query("""
       SELECT t.accountNumber,
       SUM(CASE WHEN t.transactionType = 'DEPOSIT' THEN t.amount ELSE 0 END) AS depositAmount,
       SUM(CASE WHEN t.transactionType = 'WITHDRAWAL' THEN t.amount ELSE 0 END) AS withdrawalAmount,
       SUM(CASE WHEN t.transactionType = 'TRANSFER' THEN t.amount ELSE 0 END) AS transferAmount
       FROM Transaction t
       WHERE t.status = 'SUCCESS'
       AND t.transactionType IN ('DEPOSIT', 'WITHDRAWAL', 'TRANSFER')
       GROUP BY t.accountNumber
       """)
    List<Object[]> getAllTransactionsByTypeAndAccount();


    /*
    *  Get total running balance based on account type
    * */

    @Query(
            """
                   SELECT t.accountNumber, t.transactionType, t.amount, t.transactionDate,
                   SUM(
                   CASE WHEN t.transactionType = ''DEPOSIT' THEN t.amount
                   WHEN t.transactionType = 'WITHDRAWAL' THEN - t.amount
                   ELSE 0
                   END 
                   ) OVER (PARTITION BY t.accountNumber 
                           ORDER BY t.transactionDate
                           ROWS BETWEEN UNBOUNDED PRECEDING AND CURRENT ROW
                           ) AS balance
                   
                   FROM Transaction t WHERE t.accountNumber = :accountNumber
                   ORDER BY t.transaction_date ASC;
                    """
    )
    List<Transaction> findTransactionHistoryByAccountNumber(@Param("accountNumber") String accountNumber);

    boolean existsByAccountNumber(String accountNumber);


}
