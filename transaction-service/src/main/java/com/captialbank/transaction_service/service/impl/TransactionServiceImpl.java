package com.captialbank.transaction_service.service.impl;

import com.captialbank.transaction_service.client.AccountFeignClient;
import com.captialbank.transaction_service.constants.*;
import com.captialbank.transaction_service.controller.ApiResponse;
import com.captialbank.transaction_service.dtos.*;
import com.captialbank.transaction_service.entity.Transaction;
import com.captialbank.transaction_service.entity.TransactionLimit;
import com.captialbank.transaction_service.exception.*;
import com.captialbank.transaction_service.mappers.TransactionMapper;
import com.captialbank.transaction_service.repositires.TransactionLimitRepository;
import com.captialbank.transaction_service.repositires.TransactionRepository;
import com.captialbank.transaction_service.service.GeneratePdfService;
import com.captialbank.transaction_service.service.ITransactionService;
import feign.FeignException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

@Service("transactionService")
@RequiredArgsConstructor
@Slf4j
public class TransactionServiceImpl implements ITransactionService {

    private static final String PREFIX = "TRX-";
    private static final SecureRandom secureRandom = new SecureRandom();
    private static final DateTimeFormatter TRX_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss")
            .withZone(ZoneOffset.UTC);
    private final AccountFeignClient accountFeignClient;
    private final TransactionRepository transactionRepository;
    private final TransactionLimitRepository transactionLimitRepository;

    private final GeneratePdfService generatePdfService;


    @Override
    @Transactional
    public TransactionResponse deposit(TransactionRequest transactionRequest) {

        log.info("Transaction request: {}", transactionRequest);

        validateTransactionRequest(transactionRequest);

        if (transactionRepository.existsByRequestId(
                transactionRequest.getRequestId())) {

            log.warn("Duplicate request id: {}",
                    transactionRequest.getRequestId());

            throw new DuplicateTransactionException(
                    "Duplicate transaction request");
        }


        ApiResponse<UserResponse> userResponse =
                accountFeignClient.getAccountByAccountNumber(
                        transactionRequest.getAccountNumber());

        UserResponse userData = userResponse.getData();

        AccountResponse accountResponse = userData.getAccounts()
                .stream()
                .findFirst()
                .orElseThrow(() -> {

                    log.warn("Account not found: {}",
                            transactionRequest.getAccountNumber());

                    return new AccountNotFoundException(
                            "Account not found"
                    );
                });

        validateAccount(accountResponse);

        if (KycStatus.PENDING.name()
                .equals(userData.getKycStatus()) || KycStatus.REJECTED.name()
                .equals(userData.getKycStatus())) {

            log.warn("KYC is not completed for account: {}",
                    transactionRequest.getAccountNumber());

            throw new KycPendingException(
                    "KYC verification pending");
        }


        BigDecimal todayTransactionTotal =
                transactionRepository.getTodayTransactionTotal(
                        transactionRequest.getAccountNumber(),
                        transactionRequest.getTransactionType()
                );

        if (todayTransactionTotal == null) {
            todayTransactionTotal = BigDecimal.ZERO;
        }

        TransactionLimit transactionLimit =
                transactionLimitRepository
                        .findByAccountTypeAndTransactionTypeAndActiveTrue(
                                parseAccountType(accountResponse.getAccountType()),
                                TransactionType.DEPOSIT
                        )
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "Transaction limit not configured"));

        if (transactionRequest.getAmount()
                .compareTo(transactionLimit.getPerTransactionLimit()) > 0) {

            throw new TransactionLimitExceededException(
                    "Amount exceeds per transaction limit");
        }


        BigDecimal totalAfterDeposit =
                todayTransactionTotal.add(
                        transactionRequest.getAmount());

        if (totalAfterDeposit.compareTo(
                transactionLimit.getDailyLimit()) > 0) {

            throw new TransactionLimitExceededException(
                    "Daily transaction limit exceeded");
        }

        Transaction transaction = Transaction.builder()
                .transactionReferenceId(generateReferenceId())
                .requestId(generateUniqueRequestId())
                .accountNumber(transactionRequest.getAccountNumber())
                .amount(transactionRequest.getAmount())
                .balanceBefore(accountResponse.getBalance())
                .currency(transactionRequest.getCurrency())
                .status(TransactionStatus.PENDING)
                .remarks("Deposit initiated")
                .transactionType(TransactionType.TRANSACTION_TYPE_INITIATION)
                .transactionDate(LocalDateTime.now())
                .build();
        Transaction savedTransaction = transactionRepository.save(transaction);

        try {

            DepositRequest depositRequest = DepositRequest.builder()
                    .accountNumber(transactionRequest.getAccountNumber())
                    .transactionId(transactionRequest.getRequestId())
                    .amount(transactionRequest.getAmount())
                    .build();

            accountFeignClient.depositAmount(transactionRequest.getAccountNumber(),
                    depositRequest);

            savedTransaction.setBalanceAfter(depositRequest.getAmount().add(savedTransaction.getBalanceBefore()));
            savedTransaction.setStatus(
                    TransactionStatus.SUCCESS);
            savedTransaction.setTransactionType(TransactionType.DEPOSIT);

            savedTransaction.setRemarks(
                    "Cash deposited successfully");

            transactionRepository.save(savedTransaction);

            log.info("""
                            Deposit successful.
                            Account Number: {}
                            Transaction Reference: {}
                            Amount: {}
                            """,
                    transactionRequest.getAccountNumber(),
                    savedTransaction.getTransactionReferenceId(),
                    transactionRequest.getAmount());

        } catch (FeignException ex) {
            log.error("""
                            Deposit failed.
                            Account Number: {}
                            Reason: {}
                            """,
                    transactionRequest.getAccountNumber(),
                    ex.getMessage());

            savedTransaction.setRemarks("Cash Deposit Failed");
            savedTransaction.setStatus(TransactionStatus.FAILED);
            transactionRepository.save(savedTransaction);
            throw new CashDepositFailedException("Cash Deposit Failed");
        }
        TransactionResponse transactionResponse = TransactionMapper.toResponse(savedTransaction);
        return transactionResponse;
    }

    /*
     *  Withdraw method
     * */
    @Override
    @Transactional
    public TransactionResponse withdraw(TransactionRequest transactionRequest) {

        validateTransactionRequest(transactionRequest);

        if (transactionRepository.existsByRequestId(transactionRequest.getRequestId())) {
            log.error("Transaction already exists {}", transactionRequest.getRequestId());
            throw new DuplicateResourceException("Transaction already exists");
        }

        ApiResponse<UserResponse> apiResponse = accountFeignClient.getAccountByAccountNumber(transactionRequest.getAccountNumber());
        if (apiResponse.getData() == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "UserResponse data is null");
        }

        UserResponse userResponse = apiResponse.getData();
        if (userResponse.getAccounts().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "AccountResponse data is null");
        }

        AccountResponse accountResponse = userResponse.getAccounts().stream()
                .filter(account -> account.getAccountNumber().equals(transactionRequest.getAccountNumber()))
                .findFirst()
                .orElseThrow(() -> new AccountNotFoundException("Account not found"));

        if (accountResponse.getBalance().compareTo(transactionRequest.getAmount()) <= 0) {
            throw new ResponseStatusException(HttpStatus.valueOf(ErrorCode.INSUFFICIENT_BALANCE.toString()), "Insufficient balance");
        }

        validateAccount(accountResponse);
        BigDecimal todayTransactionTotal = transactionRepository.getTodayTransactionTotal(transactionRequest.getAccountNumber(), TransactionType.WITHDRAWAL);
        todayTransactionTotal = Optional.ofNullable(todayTransactionTotal).orElse(BigDecimal.ZERO);

        TransactionLimit transactionLimit = transactionLimitRepository.findByAccountTypeAndTransactionTypeAndActiveTrue
                        (parseAccountType(accountResponse.getAccountType()), TransactionType.WITHDRAWAL)
                .orElseThrow(() -> {
                    log.error("Transaction limit not found");
                    throw new ResponseStatusException(HttpStatus.valueOf(ErrorCode.TRANSACTION_LIMIT_NOT_FOUND.toString()), "Transaction limit not found");
                });

        BigDecimal afterTodayTransactionTotal = todayTransactionTotal.add(transactionRequest.getAmount());

        if (afterTodayTransactionTotal.compareTo(transactionLimit.getPerTransactionLimit()) > 0) {
            log.error(" today transaction limit is exceeded {} ", transactionLimit);
            throw new TransactionLimitExceededException("Transaction limit is exceeded");
        }

        Transaction transaction = Transaction.builder()
                .transactionReferenceId(generateReferenceId())
                .requestId(generateUniqueRequestId())
                .accountNumber(transactionRequest.getAccountNumber())
                .amount(transactionRequest.getAmount())
                .balanceBefore(accountResponse.getBalance())
                .currency(transactionRequest.getCurrency())
                .status(TransactionStatus.PENDING)
                .remarks("Withdraw initiated")
                .transactionType(TransactionType.TRANSACTION_TYPE_INITIATION)
                .transactionDate(LocalDateTime.now())
                .build();
        Transaction savedTransaction = transactionRepository.save(transaction);

        log.info("Transaction saved {}", savedTransaction);
        WithdrawRequest withdrawRequest = WithdrawRequest.builder()
                .accountNumber(transactionRequest.getAccountNumber())
                .withdrawAmount(transactionRequest.getAmount())
                .transactionId(transactionRequest.getRequestId())
                .build();
        try {
            accountFeignClient.withdrawAmount(transactionRequest.getAccountNumber(), withdrawRequest);
            savedTransaction.setBalanceAfter(accountResponse.getBalance().subtract(transactionRequest.getAmount()));
            savedTransaction.setTransactionType(TransactionType.WITHDRAWAL);
            savedTransaction.setStatus(TransactionStatus.SUCCESS);
            savedTransaction.setRemarks("Withdrawal successful");
            savedTransaction.setTransactionDate(LocalDateTime.now());
            transactionRepository.save(savedTransaction);


            log.info("""
                            Withdraw successful.
                            Account Number: {}
                            Transaction Reference: {}
                            Amount: {}
                            """,
                    transactionRequest.getAccountNumber(),
                    savedTransaction.getTransactionReferenceId(),
                    transactionRequest.getAmount());

        } catch (FeignException feignException) {
            log.error("""
                            Deposit failed.
                            Account Number: {}
                            Reason: {}
                            """,
                    transactionRequest.getAccountNumber(),
                    feignException.getMessage());
            savedTransaction.setRemarks("Failed to withdraw amount");
            savedTransaction.setStatus(TransactionStatus.FAILED);
            savedTransaction.setFailureReason(feignException.getMessage());
            savedTransaction.setTransactionDate(LocalDateTime.now());
            transactionRepository.save(savedTransaction);
            throw new ResponseStatusException(HttpStatus.valueOf(ErrorCode.INTERNAL_SERVER_ERROR.toString()), "Failed to withdraw amount");
        }
        return TransactionMapper.toResponse(savedTransaction);
    }

    /*
     *  generate unique referenceId
     * */
    private String generateReferenceId() {
        String timeStamp = TRX_FORMATTER.format(Instant.now());
        String uniquePart = UUID.randomUUID().toString().replace("-", "");
        return "TRX-" + timeStamp + "-" + uniquePart;
    }

    @Override
    @Transactional
    public void createTransactionLimit(TransactionLimitRequest limitRequest) {

        validateTransactionLimit(limitRequest);

        AccountType accountType = parseAccountType(limitRequest.getAccountType());

        TransactionType transactionType = parseTransactionType(limitRequest.getTransactionType());

        boolean exists = transactionLimitRepository.existsByAccountTypeAndTransactionType(accountType, transactionType);
        if (exists) {
            throw new DuplicateResourceException("Transaction limit already exists");
        }

        TransactionLimit transactionLimit = TransactionLimit.builder()
                .accountType(accountType)
                .transactionType(transactionType)
                .dailyLimit(limitRequest.getAmount())
                .perTransactionLimit(
                        limitRequest.getPerTransactionLimit()
                )
                .active(true)
                .build();
        transactionLimitRepository.save(transactionLimit);
    }

    @Override
    @Transactional
    public TransferResponse transfer(TransferRequest transferRequest) {

        if (Objects.isNull(transferRequest)) {
            throw new IllegalArgumentException("Transfer request cannot be null");
        }
        if (Objects.equals(transferRequest.getFromAccountNumber(), transferRequest.getToAccountNumber())) {

            throw new IllegalArgumentException("From account number cannot be same as to account number");
        }

        UserResponse senderDetails = accountFeignClient.getAccountByAccountNumber(transferRequest.getFromAccountNumber()).getData();

        AccountResponse senderAccountDetails = senderDetails.getAccounts().stream()
                .filter(account -> Objects.equals(account.getAccountNumber(),
                        transferRequest.getFromAccountNumber()))
                .findFirst()
                .orElseThrow(
                        () -> {
                            log.error("Sender account not found {},", transferRequest.getFromAccountNumber());
                            return new AccountNotFoundException("Sender account not found");
                        }
                );
        validateAccount(senderAccountDetails);

        if (senderAccountDetails.getBalance().compareTo(transferRequest.getAmount()) < 0) {
            log.error("Sender account balance is less than transfer amount");
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Insufficient balance");
        }

        BigDecimal todayTransactionTotal = Optional.ofNullable(
                transactionRepository.getTodayTransactionTotal(
                        transferRequest.getFromAccountNumber(),
                        parseTransactionType(
                                transferRequest.getTransactionType())
                )
        ).orElse(BigDecimal.ZERO);

        TransactionLimit transactionLimit = transactionLimitRepository.findByAccountTypeAndTransactionTypeAndActiveTrue(
                parseAccountType(transferRequest.getAccountTyp()),
                parseTransactionType(transferRequest.getTransactionType())
        ).orElseThrow(
                () -> {
                    log.error("Transaction limit not found");
                    return new ResponseStatusException(HttpStatus.BAD_REQUEST,
                            "Transaction Limit not found ");
                }
        );

        BigDecimal afterTotalAmount = todayTransactionTotal.add(transferRequest.getAmount());

        if (afterTotalAmount.compareTo(transactionLimit.getDailyLimit()) > 0) {
            log.error("Daily transaction limit exceeded");

            throw new TransactionLimitExceededException(
                    "Transaction limit is exceeded"
            );
        }

        Transaction transaction = Transaction.builder()
                .transactionReferenceId(generateReferenceId())
                .requestId(generateUniqueRequestId())
                .accountNumber(transferRequest.getFromAccountNumber())
                .fromAccount(transferRequest.getFromAccountNumber())
                .toAccount(transferRequest.getToAccountNumber())
                .amount(transferRequest.getAmount())
                .balanceBefore(senderAccountDetails.getBalance())
                .currency(transferRequest.getCurrency())
                .status(TransactionStatus.PENDING)
                .transactionType(TransactionType.TRANSFER)
                .remarks("Transfer initiated")
                .transactionDate(LocalDateTime.now())
                .build();

        Transaction savedTransaction = transactionRepository.save(transaction);
        log.info("Transaction saved information {} " + savedTransaction.getRequestId());

        boolean withdrawSuccess = false;

        try {
            WithdrawRequest withdrawRequest =
                    WithdrawRequest.builder()
                            .transactionId(savedTransaction.getRequestId())
                            .accountNumber(
                                    transferRequest.getFromAccountNumber())
                            .withdrawAmount(
                                    transferRequest.getAmount())
                            .build();

            log.info("Withdrawing amount from sender account");

            accountFeignClient.withdrawAmount(
                    transferRequest.getFromAccountNumber(),
                    withdrawRequest
            );

            withdrawSuccess = true;

            UserResponse receiverResponse = accountFeignClient.getAccountByAccountNumber(transferRequest.getToAccountNumber()).getData();

            AccountResponse receiverAccountDetails = receiverResponse.getAccounts()
                    .stream()
                    .filter(account ->
                            Objects.equals(account.getAccountNumber(),
                                    transferRequest.getToAccountNumber())
                    )
                    .findFirst()
                    .orElseThrow(() -> {

                        log.error("""
                                        Invalid to account number : {}
                                        """,
                                transferRequest.getToAccountNumber());
                        return new AccountNotFoundException(
                                "Invalid to account number"
                        );
                    });

            validateAccount(receiverAccountDetails);

            DepositRequest depositRequest = DepositRequest.builder()
                    .transactionId(savedTransaction.getRequestId())
                    .accountNumber(transferRequest.getToAccountNumber())
                    .amount(transferRequest.getAmount())
                    .build();

            log.info("Depositing amount to receiver account");

            accountFeignClient.depositAmount(
                    transferRequest.getToAccountNumber(),
                    depositRequest
            );

            savedTransaction.setStatus(
                    TransactionStatus.SUCCESS);

            savedTransaction.setBalanceAfter(
                    senderAccountDetails.getBalance()
                            .subtract(transferRequest.getAmount()));

            savedTransaction.setRemarks(
                    transferRequest.getRemarks());

            savedTransaction.setTransactionType(
                    TransactionType.TRANSFER);


            savedTransaction.setTransactionDate(
                    LocalDateTime.now());

            transactionRepository.save(savedTransaction);

        } catch (FeignException ex) {

            log.error("Transfer failed : {}", ex.getMessage());

            if (withdrawSuccess) {

                try {

                    log.info("Refunding amount to sender");

                    DepositRequest refundRequest =
                            DepositRequest.builder()
                                    .transactionId(
                                            savedTransaction.getRequestId())
                                    .accountNumber(
                                            transferRequest.getFromAccountNumber())
                                    .amount(
                                            transferRequest.getAmount())
                                    .build();

                    accountFeignClient.depositAmount(
                            transferRequest.getFromAccountNumber(),
                            refundRequest
                    );

                    savedTransaction.setStatus(
                            TransactionStatus.COMPENSATED);

                    savedTransaction.setRemarks(
                            "Receiver deposit failed. Amount refunded");

                } catch (Exception refundException) {

                    savedTransaction.setStatus(
                            TransactionStatus.REFUND_FAILED);

                    savedTransaction.setRemarks(
                            "Refund also failed");

                    savedTransaction.setFailureReason(
                            refundException.getMessage());

                    transactionRepository.save(savedTransaction);

                    throw new ResponseStatusException(
                            HttpStatus.INTERNAL_SERVER_ERROR,
                            "Refund failed");
                }

            } else {

                savedTransaction.setStatus(
                        TransactionStatus.FAILED);

                savedTransaction.setRemarks(
                        "Withdraw failed");
            }

            savedTransaction.setFailureReason(
                    ex.getMessage());

            savedTransaction.setTransactionDate(
                    LocalDateTime.now());

            transactionRepository.save(savedTransaction);

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Transfer failed");
        }


        TransferResponse transferResponse = toResponse(savedTransaction);

        transferResponse.setReferenceId(savedTransaction.getRequestId());

        return transferResponse;
    }

    @Override
    public TransactionResponse getTransactionByReferenceId(String referenceId) {

        Optional.ofNullable(referenceId)
                .filter( id -> !id.isBlank())
                .orElseThrow(
                        () -> new IllegalArgumentException("ReferenceId cannot be null or blank"));

          log.info("Fetching transaction with referenceId: {}", referenceId);
        return transactionRepository.findByTransactionReferenceId(referenceId)
                .map(transaction -> TransactionMapper.toResponse(transaction))
                .orElseThrow(() ->
                        new TransactionNotFoundException(
                                "Transaction not found with reference id: " + referenceId
                        )
                );

    }

    @Override
    public byte[] generateStatement(StatementRequest statementRequest) {

        List<Transaction>  transactionList = transactionRepository.findByAccountNumberAndTransactionDateBetween(
                statementRequest.getAccountNumber(),
                statementRequest.getFromDate(),
                statementRequest.getToDate());

        if( transactionList.isEmpty()) {
            throw new IllegalArgumentException(
                    "No transactions found"
            );
        }


        return generatePdfService.generateStatementPdf(
                transactionList,
                statementRequest.getAccountNumber(),
                statementRequest.getFromDate(),
                statementRequest.getToDate()
        );
    }

    @Override
    public void getAllTransactionsByTypeAndAccount() {

       List<Object[]>  results = transactionRepository.getAllTransactionsByTypeAndAccount();

       results.forEach(
               row -> {
                   String account        = (String) row[0];
                   BigDecimal deposit    = (BigDecimal) row[1];
                   BigDecimal withdrawal = (BigDecimal) row[2];
                   BigDecimal transfer   = (BigDecimal) row[3];

                   System.out.println(account +
                           " | Deposit: " + deposit +
                           " | Withdrawal: " + withdrawal +
                           " | Transfer: " + transfer);
               });

    }

    @Override
    public List<TransactionHistory> getTransactionHistoryByAccountNumber(String accountNumber) {

        if (!transactionRepository.existsByAccountNumber(accountNumber)) {
            throw new AccountNotFoundException(
                    "Account not found: " + accountNumber);
        }

       return transactionRepository.findTransactionHistoryByAccountNumber(accountNumber)
               .stream().map(transaction ->
                       new TransactionHistory(transaction.getAccountNumber(),
                               String.valueOf(transaction.getTransactionType()),
                               transaction.getAmount(),
                               transaction.getTransactionDate(),
                               transaction.getAmount())).toList();
    }


    private TransferResponse toResponse(Transaction transaction) {

        return TransferResponse.builder()
                .fromAccountNumber(transaction.getFromAccount())
                .sentAmount(transaction.getAmount())
                .toAccountNumber(transaction.getToAccount())
                .receivedAmount(transaction.getAmount())
                .transactionStatus(transaction.getStatus().name())
                .transactionDate(transaction.getTransactionDate())
                .build();
    }

    /*
     *  validate transaction limit
     * */

    private void validateTransactionLimit(TransactionLimitRequest limit) {
        if (Objects.isNull(limit)) {
            throw new IllegalArgumentException("Transaction limit cannot be null");
        }

        if (limit.getAmount() == null || limit.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Transaction limit amount cannot be negative");
        }

        if (limit.getPerTransactionLimit() == null || limit.getPerTransactionLimit().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Transaction limit per transaction cannot be negative");
        }

        if (limit.getPerTransactionLimit()
                .compareTo(limit.getAmount()) > 0) {

            throw new IllegalArgumentException(
                    "Per transaction limit cannot exceed daily limit"
            );
        }
    }

    private AccountType parseAccountType(String accountType) {

        try {
            return
                    AccountType.valueOf(accountType.toUpperCase());
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid account type");
        }
    }

    private TransactionType parseTransactionType(
            String transactionType) {

        try {
            return TransactionType.valueOf(
                    transactionType.toUpperCase()
            );
        } catch (Exception ex) {

            throw new IllegalArgumentException(
                    "Invalid transaction type"
            );
        }
    }


    /*
     *  Validate Transaction Request
     * */

    private void validateTransactionRequest(TransactionRequest transactionRequest) {

        if (Objects.isNull(transactionRequest)) {
            throw new IllegalArgumentException(
                    "Transaction request cannot be null"
            );
        }

        if (transactionRequest.getAmount() == null || transactionRequest.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Transaction amount cannot be negative");
        }
    }

    private void validateAccount(AccountResponse accountResponse) {

        if (accountResponse == null) {
            throw new IllegalArgumentException("Account not found");
        }

        if (!AccountStatus.ACTIVE.name().equals(accountResponse.getAccountStatus())) {
            throw new AccountInactiveException("Account is inactive");
        }

        if (accountResponse.getBalance().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Account balance cannot be negative");
        }

    }

    /*
     *  Generate unique Request ID
     * */
    private String generateUniqueRequestId() {
        return PREFIX + UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 10)
                .toUpperCase();
    }

    private void compensateWithdraw(Transaction transaction) {

        DepositRequest refundRequest = DepositRequest.builder()
                .accountNumber(transaction.getFromAccount())
                .amount(transaction.getAmount())
                .build();

        accountFeignClient.depositAmount(
                transaction.getFromAccount(),
                refundRequest
        );
    }

}
