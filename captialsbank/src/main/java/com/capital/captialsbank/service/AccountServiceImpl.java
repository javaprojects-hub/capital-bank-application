package com.capital.captialsbank.service;

import com.capital.captialsbank.constants.AccountStatus;
import com.capital.captialsbank.constants.AccountType;
import com.capital.captialsbank.constants.CapitalsConstants;
import com.capital.captialsbank.constants.KycStatus;
import com.capital.captialsbank.constants.Role;
import com.capital.captialsbank.constants.Status;
import com.capital.captialsbank.dtos.*;
import com.capital.captialsbank.exception.*;
import com.capital.captialsbank.mappers.AccountMapper;
import com.capital.captialsbank.mappers.UserMapper;
import com.capital.captialsbank.model.Account;
import com.capital.captialsbank.model.User;
import com.capital.captialsbank.repository.AccountRepository;
import com.capital.captialsbank.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import com.capital.captialsbank.events.AccountEventCreated;
import com.capital.captialsbank.events.MoneyDepositEvent;
import com.capital.captialsbank.events.MoneyWithdrawalEvent;
import com.capital.captialsbank.model.OutboxEvent;
import com.capital.captialsbank.repository.OutboxRepository;
import com.capital.captialsbank.model.ProcessedTransaction;
import com.capital.captialsbank.repository.ProcessedTransactionRepository;
import org.springframework.security.crypto.password.PasswordEncoder;


@Service
@Slf4j
@AllArgsConstructor
public class AccountServiceImpl implements IAccountService {

    private final SecureRandom secureRandom = new SecureRandom();
    private final UserRepository userRepository;
    private final AccountRepository accountRepository;
    private final ObjectMapper objectMapper;

    private final OutboxRepository outboxRepository;
    private final ProcessedTransactionRepository processedTransactionRepository;
    private final PasswordEncoder passwordEncoder;

    private static final String ACCOUNT_NUMBER_PREFIX = "CAP2122";
    private static final int ACCOUNT_NUMBER_LENGTH = 16;
    private static final int DIGITS_LENGTH = ACCOUNT_NUMBER_LENGTH - ACCOUNT_NUMBER_PREFIX.length();
    private static final Pattern MOBILE_NUMBER_PATTERN = Pattern.compile("^[6-9]\\d{9}$");

    @Override
    @Transactional
    public UserResponse createAccount(UserRequest userRequest) {

        if (userRequest == null) {
            throw new IllegalArgumentException("User request cannot be null");
        }

        log.info("Starting account creation for mobile: {}", maskMobileNumber(userRequest.getMobileNumber()));

        validateUserRequest(userRequest);

        // check if user already exists
        userRepository.findByMobileNumber(userRequest.getMobileNumber())
                .ifPresent(existingUser -> {
                    log.warn("Attempt to create duplicate account for mobile: {}", maskMobileNumber(userRequest.getMobileNumber()));
                    throw new UserAlreadyExistedException("User with this mobile number already exists");
                });

        User user = UserMapper.mapsToEntity(userRequest);
        initializeUserDefaults(user);

        Account account = createAccount(user, userRequest.getAccountType());

        user.getAccounts().add(account);
        account.setUser(user);

        try {
            user = userRepository.save(user);
            log.info("Successfully created account for user ID: {}, mobile: {}",
                    user.getId(), maskMobileNumber(user.getMobileNumber()));

           AccountEventCreated event = new AccountEventCreated(

                          UUID.randomUUID(),
                          account.getAccountNumber(),
                         account.getAccountType().name(),
                         account.getCreatedAt()
            );

        OutboxEvent outboxEvent = new OutboxEvent();
        
        outboxEvent.setEventId(event.eventId().toString());
        outboxEvent.setAggregateType("ACCOUNT");
        outboxEvent.setAggregateId(account.getId().toString());
        outboxEvent.setEventType("ACCOUNT_CREATED");
        /* MARKED: Routing metadata is immutable and persisted for deterministic replay. */
        outboxEvent.setTopic("account-created");
        outboxEvent.setPartitionKey(account.getAccountNumber());
        outboxEvent.setEventVersion(1);
        outboxEvent.setPayload(serializeOutboxPayload(event));
        outboxEvent.setStatus("NEW");
        outboxEvent.setRetryCount(0);
        outboxEvent.setCreatedAt(LocalDateTime.now());
       
        outboxRepository.save(outboxEvent);


        
        } catch (DataIntegrityViolationException e) {
            log.error("Data integrity violation while creating account for mobile: {}",
                    maskMobileNumber(userRequest.getMobileNumber()), e.getMessage());
            throw new RuntimeException("Failed to create account due to data constraint violation");
        } catch (Exception e) {
            log.error("Unexpected error while creating account for mobile: {}",
                    maskMobileNumber(userRequest.getMobileNumber()), e);
            throw new RuntimeException("Failed to create account. Please try again later.");
        }

        UserResponse userResponse = UserMapper.mapsToResponse(user);
        userResponse.setAccounts(user.getAccounts().stream()
                .map(AccountMapper::mapsToResponse)
                .collect(Collectors.toList()));

        log.info("Account creation completed successfully for user ID: {}", user.getId());
        return userResponse;
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getUserDetailsByMobileNumber(String mobileNumber) {

        if (!StringUtils.hasText(mobileNumber)) {
            throw new IllegalArgumentException("Mobile number is required");
        }

        if (!MOBILE_NUMBER_PATTERN.matcher(mobileNumber).matches()) {
            throw new IllegalArgumentException("Invalid mobile number format");
        }
        log.info("Starting user details retrieval for mobile: {}", maskMobileNumber(mobileNumber));


        User user = userRepository.findByMobileNumber(mobileNumber)
                .orElseThrow(() -> {
                    log.warn("User not found with this ", maskMobileNumber(mobileNumber));
                    return new UserNotFoundException("User not found with mobile number: " + mobileNumber);
                });
        UserResponse userResponse = UserMapper.mapsToResponse(user);

        if (user.getAccounts() != null) {
            userResponse.setAccounts(user.getAccounts()
                    .stream()
                    .map(AccountMapper::mapsToResponse)
                    .collect(Collectors.toList()));
        }

        log.info("Successfully retrieved user details for mobile: {}", maskMobileNumber(mobileNumber));
        return userResponse;
    }

    @Override
    @Transactional
    public UserResponse updateUserDetails(UserUpdateRequest userUpdateRequest) {
        if (userUpdateRequest == null
                || !StringUtils.hasText(userUpdateRequest.getMobileNumber())) {
            throw new IllegalArgumentException("User update request and mobile number are required");
        }

        log.info("Starting user details update for mobile: {}", maskMobileNumber(userUpdateRequest.getMobileNumber()));

        User user = userRepository.findByMobileNumber(userUpdateRequest.getMobileNumber())
                .orElseThrow(
                        () -> {
                            log.warn("User not found with this mobile number: {}", maskMobileNumber(userUpdateRequest.getMobileNumber()));
                            return new UserNotFoundException("User not found with mobile number: " + userUpdateRequest.getMobileNumber());
                        }
                );
        if (userUpdateRequest.getFirstName() != null) {
            user.setFirstName(userUpdateRequest.getFirstName());
        }

        if (userUpdateRequest.getLastName() != null) {
            user.setLastName(userUpdateRequest.getLastName());
        }
        if (userUpdateRequest.getEmail() != null) {
            user.setEmail(userUpdateRequest.getEmail());
        }
        if (userUpdateRequest.getDateOfBirth() != null) {
            user.setDateOfBirth(userUpdateRequest.getDateOfBirth());

        }
        user.setUpdatedAt(LocalDateTime.now());

        User savedUser = user = userRepository.save(user);

        return UserMapper.mapsToResponse(savedUser);
    }

    @Override
    @Transactional
    public void markUserAsInactive(String mobileNumber, Status status) {
        if (!StringUtils.hasText(mobileNumber)) {
            throw new IllegalArgumentException("Mobile number is required");
        }
        if (status == null) {
            throw new IllegalArgumentException("Status is required");
        }

        User user = userRepository.findByMobileNumber(mobileNumber)
                .orElseThrow(() -> {
                    log.warn("User not found with mobile number: {}",
                            maskMobileNumber(mobileNumber));
                    return new UserNotFoundException(
                            "User not found with mobile number: " + mobileNumber
                    );
                });

        switch (status) {
            case BLOCKED -> {
                if (Status.BLOCKED.equals(user.getStatus())) {
                    throw new UserAlreadyBlockedException("User account already blocked");
                }
                user.setStatus(Status.BLOCKED);
                accountRepository.updateAccountStatusByUserId(
                        user.getId(),
                        AccountStatus.BLOCKED
                );
                log.info("User account blocked successfully for mobile: {}", maskAccountNumber(user.getAccounts()
                        .stream().findFirst().map(Account::getAccountNumber).orElse(null)));
            }

            case INACTIVE -> {
                if (Status.INACTIVE.equals(user.getStatus())) {
                    throw new UserInactiveException("User account already inactive");
                }
                user.setStatus(Status.INACTIVE);
                accountRepository.updateAccountStatusByUserId(
                        user.getId(),
                        AccountStatus.INACTIVE
                );
                log.info("User account marked as inactive successfully for mobile: {}", maskAccountNumber(user.getAccounts()
                        .stream().findFirst().map(Account::getAccountNumber).orElse(null
                        )));
            }

            case ACTIVE -> {
                user.setStatus(Status.ACTIVE);
                accountRepository.updateAccountStatusByUserId(
                        user.getId(),
                        AccountStatus.ACTIVE
                );

                log.info("User reactivated successfully");
            }

            default -> throw new IllegalArgumentException("Invalid status");
        }

        user.setUpdatedAt(LocalDateTime.now());
        userRepository.save(user);

    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getUserDetailsById(Long id) {

        log.info("Fetching user details for id: {}", id);

        User user = userRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("User not found with id: {}", id);
                    return new UserNotFoundException("User not found with id: " + id);
                });

        UserResponse userResponse = UserMapper.mapsToResponse(user);

        userResponse.setAccounts(
                user.getAccounts()
                        .stream()
                        .map(AccountMapper::mapsToResponse)
                        .toList()
        );

        return userResponse;
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {

        return userRepository.findAll()
                .stream()
                .map(user -> {

                    if (Objects.isNull(user.getAccounts())
                            || user.getAccounts().isEmpty()) {

                        throw new AccountNotFoundException(
                                "No accounts found for user: " + user.getId()
                        );
                    }

                    UserResponse userResponse =
                            UserMapper.mapsToResponse(user);

                    userResponse.setAccounts(
                            user.getAccounts()
                                    .stream()
                                    .map(AccountMapper::mapsToResponse)
                                    .toList()
                    );

                    return userResponse;
                })
                .toList();
    }

    @Override
    @Transactional
    public UserResponse getUserDetailsByAccountNumber(String accountNumber) {

        log.info("Fetching user details for account: {}",
                maskAccountNumber(accountNumber));

        if (!StringUtils.hasText(accountNumber)) {
            throw new IllegalArgumentException("Account number is required");
        }

        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> {
                    log.warn("Account not found: {}",
                            maskAccountNumber(accountNumber));
                    return new AccountNotFoundException(
                            "Account not found with account number: " + accountNumber
                    );
                });

        User user = Optional.ofNullable(account.getUser())
                .orElseThrow(() -> {
                    log.error("No user linked to account: {}",
                            maskAccountNumber(accountNumber));
                    return new UserNotFoundException(
                            "No user linked to this account"
                    );
                });

        return UserMapper.mapsToResponse(user);
    }

    @Override
    @Transactional
    public void updateKycStatus(String mobileNumber, KycStatusRequest kycStatusRequest) {
        if (!StringUtils.hasText(mobileNumber)) {
            throw new IllegalArgumentException("Mobile number is required");
        }
        if (kycStatusRequest == null) {
            throw new IllegalArgumentException("KYC status request is required");
        }

        User user = userRepository.findByMobileNumber(mobileNumber)
                .orElseThrow(() -> {
                    log.warn("User not found with mobile number: {}", mobileNumber);
                    return new UserNotFoundException("User not found with mobile number: " + mobileNumber);
                });
        com.capital.captialsbank.constants.KycStatus currentStatus = user.getKycStatus();
        if (currentStatus == null) {
            currentStatus = KycStatus.PENDING;
            user.setKycStatus(currentStatus);
        }
        KycStatus newStatus = kycStatusRequest.getKycStatus();

        if (newStatus == null) {
            throw new IllegalArgumentException("KYC status cannot be null");
        }

        switch (currentStatus) {

            case PENDING, UNVERIFIED, REJECTED -> {
                user.setKycStatus(newStatus);
            }

            case VERIFIED -> {
                throw new IllegalStateException("KYC already approved");
            }
            default -> throw new IllegalArgumentException("Invalid KYC status");
        }

        user.setUpdatedAt(LocalDateTime.now());
        userRepository.save(user);

    }

    @Override
    public List<UserResponse> getPendingKycUsers() {

        return userRepository.findByKycStatus(KycStatus.PENDING)
                .stream()
                .map(user -> {
                    UserResponse userResponse = UserMapper.mapsToResponse(user);
                    if (user.getAccounts() != null && !user.getAccounts().isEmpty()) {
                        userResponse.setAccounts(
                                user.getAccounts()
                                        .stream()
                                        .map(AccountMapper::mapsToResponse)
                                        .toList()
                        );
                    }
                    return userResponse;
                })
                .toList();

    }

    @Override
    @Transactional
    public void deposit(String accountNumber,  DepositRequest depositRequest) {
        if (!StringUtils.hasText(accountNumber) || depositRequest == null) {
            throw new IllegalArgumentException("Account number and deposit request are required");
        }

        log.info("Deposit method started for account: {}",
                accountNumber);

        /*try {
            Thread.sleep(10000);
        } catch(InterruptedException interruptedException) {
            log.error("InterruptedException occurred", interruptedException);
            Thread.currentThread().interrupt();
            throw new RuntimeException("Thread interrupted", interruptedException);

        }*/

        Account account = accountRepository.findByAccountNumberForUpdate(accountNumber)
                .orElseThrow(
                        () -> {
                            log.warn("Account not found: {}", accountNumber);
                            return new AccountNotFoundException("Account not found with account number: " + accountNumber);
                        });

        if(account.getAccountStatus() !=  AccountStatus.ACTIVE) {
            log.warn("Account is not active: {}",
                    accountNumber);

            throw new AccountNotActiveException(
                    "Account is not active");
        }

        if (depositRequest.getAmount() == null
                || depositRequest.getAmount()
                .compareTo(BigDecimal.ZERO) <= 0) {

            log.warn("Invalid deposit amount: {}",
                    depositRequest.getAmount());

            throw new IllegalArgumentException(
                    "Amount must be greater than zero");
        }
        validateAndCheckTransactionId(
                account,
                depositRequest.getTransactionId(),
                "DEPOSIT");

       BigDecimal oldBalance = account.getBalance();
        BigDecimal newBalance =
                oldBalance.add(depositRequest.getAmount());

        account.setBalance(newBalance);
        account.setAvailableBalance(newBalance);

        account.setLastTransactionId(
                depositRequest.getTransactionId());

       Account savedAccount = accountRepository.save(account);

       MoneyDepositEvent event = new MoneyDepositEvent(
                             
                                UUID.randomUUID(),
                                savedAccount.getAccountNumber(),
                                /* MARKED: Exact decimal value for financial event contract. */
                                depositRequest.getAmount(),
                                savedAccount.getAvailableBalance(),
                                "Money is deposited successflly",
                                LocalDateTime.now()
                   );

    OutboxEvent outboxEvent = new OutboxEvent();

    outboxEvent.setEventId(event.eventId().toString());
    outboxEvent.setAggregateId(event.accountNumber());
    outboxEvent.setAggregateType("DEPOSIT");
    outboxEvent.setTopic("money-deposited");
    outboxEvent.setPartitionKey(savedAccount.getAccountNumber());
    outboxEvent.setEventVersion(1);
    outboxEvent.setPayload(serializeOutboxPayload(event));
    outboxEvent.setEventType("Money-Deposit");
    outboxEvent.setStatus("NEW");
    outboxEvent.setCreatedAt(LocalDateTime.now());
    outboxEvent.setRetryCount(0);

    outboxRepository.save(outboxEvent);
    recordProcessedTransaction(
            accountNumber,
            depositRequest.getTransactionId(),
            "DEPOSIT");

        log.info("""
            Deposit successful.
            Account: {}
            Old Balance: {}
            New Balance: {}
            """,
                accountNumber,
                oldBalance,
                newBalance);

    }

    @Override
    @Transactional
    public BigDecimal withdraw(String accountNumber,
                               WithdrawRequest withdrawRequest) {
        if (!StringUtils.hasText(accountNumber) || withdrawRequest == null) {
            throw new IllegalArgumentException("Account number and withdrawal request are required");
        }

        log.info("Withdraw method started for account: {}",
                accountNumber);

        // Lock account row
        Account account = accountRepository
                .findByAccountNumberForUpdate(accountNumber)
                .orElseThrow(() -> {

                    log.warn("Account not found: {}",
                            accountNumber);

                    return new AccountNotFoundException(
                            "Account not found with account number: "
                                    + accountNumber);
                });

        // Validate account status
        if (account.getAccountStatus() != AccountStatus.ACTIVE) {

            log.warn("Account is not active: {}",
                    accountNumber);

            throw new AccountNotActiveException(
                    "Account is not active");
        }

        // Validate amount
        if (withdrawRequest.getWithdrawAmount() == null
                || withdrawRequest.getWithdrawAmount()
                .compareTo(BigDecimal.ZERO) <= 0) {

            log.warn("Invalid withdraw amount: {}",
                    withdrawRequest.getWithdrawAmount());

            throw new IllegalArgumentException(
                    "Withdraw amount must be greater than zero");
        }

        // Validate sufficient balance
        if (account.getBalance()
                .compareTo(withdrawRequest.getWithdrawAmount()) < 0) {

            log.warn("""
                Insufficient balance.
                Current Balance: {}
                Withdraw Amount: {}
                """,
                    account.getBalance(),
                    withdrawRequest.getWithdrawAmount());

            throw new InsufficientBalanceException(
                    "Insufficient balance");
        }

        validateAndCheckTransactionId(
                account,
                withdrawRequest.getTransactionId(),
                "WITHDRAWAL");

        LocalDate today = LocalDate.now();
        if (account.getWithdrawalDate() == null
                || !today.equals(account.getWithdrawalDate())) {
            account.setWithdrawalDate(today);
            account.setDailyWithdrawnAmount(BigDecimal.ZERO);
        }

        BigDecimal dailyWithdrawnAmount =
                account.getDailyWithdrawnAmount() == null
                        ? BigDecimal.ZERO
                        : account.getDailyWithdrawnAmount();
        BigDecimal newDailyAmount =
                dailyWithdrawnAmount.add(withdrawRequest.getWithdrawAmount());

        if (account.getDailyWithdrawalLimit() != null
                && newDailyAmount.compareTo(account.getDailyWithdrawalLimit()) > 0) {
            throw new IllegalArgumentException(
                    "Daily withdrawal limit exceeded");
        }

        BigDecimal oldBalance = account.getBalance();

        BigDecimal newBalance =
                oldBalance.subtract(
                        withdrawRequest.getWithdrawAmount());

        account.setBalance(newBalance);
        account.setAvailableBalance(newBalance);
        account.setDailyWithdrawnAmount(newDailyAmount);

        account.setLastTransactionId(
                withdrawRequest.getTransactionId());

        Account savedAccount = accountRepository.save(account);
        recordProcessedTransaction(
                accountNumber,
                withdrawRequest.getTransactionId(),
                "WITHDRAWAL");

        /* MARKED: Withdrawal is written to the same database transaction as the balance change. */
        MoneyWithdrawalEvent event = new MoneyWithdrawalEvent(
                UUID.randomUUID(),
                savedAccount.getAccountNumber(),
                withdrawRequest.getWithdrawAmount(),
                savedAccount.getAvailableBalance(),
                "Money is withdrawn successfully",
                LocalDateTime.now());

        OutboxEvent outboxEvent = new OutboxEvent();
        outboxEvent.setEventId(event.eventId().toString());
        outboxEvent.setAggregateId(savedAccount.getAccountNumber());
        outboxEvent.setAggregateType("WITHDRAWAL");
        outboxEvent.setTopic("money-withdrawn");
        outboxEvent.setPartitionKey(savedAccount.getAccountNumber());
        outboxEvent.setEventVersion(1);
        outboxEvent.setPayload(serializeOutboxPayload(event));
        outboxEvent.setEventType("Money-Withdrawal");
        outboxEvent.setStatus("NEW");
        outboxEvent.setRetryCount(0);
        outboxEvent.setCreatedAt(LocalDateTime.now());
        outboxRepository.save(outboxEvent);

        log.info("""
            Withdraw successful.
            Account: {}
            Old Balance: {}
            New Balance: {}
            """,
                accountNumber,
                oldBalance,
                newBalance);

        return withdrawRequest.getWithdrawAmount();
    }


    /*
    * check balance method
    * */

    @Override
    public CheckBalanceResponse checkBalance(String accountNumber, String password) {
        if (!StringUtils.hasText(accountNumber)
                || !StringUtils.hasText(password)) {
            throw new IllegalArgumentException(
                    "Account number and password are required");
        }

       Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow( () -> {
            log.warn("account number is invalid");
            throw new AccountNotFoundException("Account not found with account number: " + accountNumber);
        });

      boolean isValid = checkPassword(account.getUser().getId(), password);
      if(!isValid) {
        throw new IllegalArgumentException("Invalid password");
      }

      CheckBalanceResponse checkBalanceResponse = new CheckBalanceResponse(
              account.getAccountNumber(), account.getBalance().doubleValue(), LocalDateTime.now()
      );

      return checkBalanceResponse;
    }

    /*
    *  Pagination and Sortting
    * */

    @Override
    public List<UserResponse> findAllUsers(int page, int pageSize) {
        if (page < 0) {
            throw new IllegalArgumentException("Page cannot be negative");
        }
        if (pageSize < 1 || pageSize > 100) {
            throw new IllegalArgumentException(
                    "Page size must be between 1 and 100");
        }

       Pageable pageable = PageRequest.of(page, pageSize);
       List<User> user = userRepository.findAll(pageable).getContent();
        return user.stream()
                .map(UserMapper::mapsToResponse)
                .toList();
    }

    /*
    * checking password method
    * */

    private boolean checkPassword(Long userId, String password) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> {
                    log.warn("User not found: {}", userId);
                    return new UserNotFoundException(
                            "User not found with id: " + userId
                    );
                });

        if (!passwordEncoder.matches(password, user.getPassword())) {
            log.warn("Invalid password for userId: {}", userId);
            throw new IllegalArgumentException("Invalid password");
        }

        return true;
    }

    private void validateUserRequest(UserRequest userRequest) {
        if (userRequest == null) {
            throw new IllegalArgumentException("User request cannot be null");
        }

        if (!StringUtils.hasText(userRequest.getMobileNumber())) {
            throw new IllegalArgumentException("Mobile number is required");
        }

        if (!MOBILE_NUMBER_PATTERN.matcher(userRequest.getMobileNumber()).matches()) {
            throw new IllegalArgumentException("Invalid mobile number format");
        }

        if (!StringUtils.hasText(userRequest.getFirstName()) || userRequest.getFirstName().trim().length() < 2) {
            throw new IllegalArgumentException("First name must be at least 2 characters");
        }

        if (!StringUtils.hasText(userRequest.getLastName()) || userRequest.getLastName().trim().length() < 2) {
            throw new IllegalArgumentException("Last name must be at least 2 characters");
        }

        if (userRequest.getDateOfBirth() == null) {
            throw new IllegalArgumentException("Date of birth is required");
        }
    }

    private void initializeUserDefaults(User user) {
        if (user.getKycStatus() == null) {
            user.setKycStatus(KycStatus.PENDING);
        }

        if (user.getAccounts() == null) {
            user.setAccounts(new ArrayList<>());
        }

        if (user.getStatus() == null) {
            user.setStatus(Status.ACTIVE);
        }

        if (user.getRole() == null) {
            user.setRole(Role.USER);
        }

        if (StringUtils.hasText(user.getPassword())) {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
        }
    }

    private void validateAndCheckTransactionId(
            Account account,
            String transactionId,
            String operation) {
        if (!StringUtils.hasText(transactionId)) {
            return;
        }
        if (processedTransactionRepository.existsByTransactionId(transactionId)
                || transactionId.equals(account.getLastTransactionId())) {
            log.warn("Duplicate {} transaction ID: {}", operation, transactionId);
            throw new IllegalArgumentException("Duplicate transaction detected");
        }
    }

    private void recordProcessedTransaction(
            String accountNumber,
            String transactionId,
            String operation) {
        if (!StringUtils.hasText(transactionId)) {
            return;
        }
        ProcessedTransaction transaction = new ProcessedTransaction();
        transaction.setTransactionId(transactionId);
        transaction.setAccountNumber(accountNumber);
        transaction.setOperation(operation);
        transaction.setProcessedAt(LocalDateTime.now());
        processedTransactionRepository.save(transaction);
    }

    private String maskMobileNumber(String mobileNumber) {
        if (!StringUtils.hasText(mobileNumber) || mobileNumber.length() < 4) {
            return "****";
        }
        return mobileNumber.substring(0, 2) + "****" + mobileNumber.substring(mobileNumber.length() - 2);
    }

    /*
     *  create Account object
     * */

    private Account createAccount(User user, AccountType accountType) {

        if (user == null) {
            throw new IllegalArgumentException("User cannot be null");
        }

        Account newAccount = new Account();
        newAccount.setUser(user);
        newAccount.setAccountNumber(generateAccountNumber());
        newAccount.setBalance(CapitalsConstants.MINIMUM_BALANCE);
        newAccount.setAvailableBalance(CapitalsConstants.MINIMUM_BALANCE);
        newAccount.setCurrency(CapitalsConstants.CURRENCY);
        newAccount.setAccountType(accountType);
        newAccount.setAccountStatus(AccountStatus.ACTIVE);
        newAccount.setIfscCode(CapitalsConstants.IFSC_CODE);
        newAccount.setBranchCode(CapitalsConstants.BRANCH_CODE);
        newAccount.setDailyWithdrawalLimit(CapitalsConstants.DAILY_WITHDRAWAL_LIMIT);
        newAccount.setMinimumBalance(CapitalsConstants.MINIMUM_BALANCE);
        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
        newAccount.setOpenedAt(now);
        newAccount.setCreatedAt(now);
        return newAccount;
    }

    /*
     *  generate unique account number
     * */
    @Transactional(readOnly = true)
    private String generateAccountNumber() {

        String accountNumber;
        int maxAttempts = 10;
        int attempts = 0;

        do {
            String number = secureRandom.ints(DIGITS_LENGTH, 0, 10)
                    .mapToObj(String::valueOf)
                    .collect(Collectors.joining());
            accountNumber = ACCOUNT_NUMBER_PREFIX + number;

            attempts++;
            if (attempts > maxAttempts) {
                log.error("Failed to generate unique account number after {} attempts", maxAttempts);
                throw new RuntimeException("Failed to generate unique account number. Please try again.");
            }

        } while (accountRepository.findByAccountNumberForUpdate(accountNumber).isPresent());

        log.debug("Generated unique account number: {}", maskAccountNumber(accountNumber));
        return accountNumber;
    }

    private String maskAccountNumber(String accountNumber) {
        if (!StringUtils.hasText(accountNumber) || accountNumber.length() < 8) {
            return "****";
        }
        return accountNumber.substring(0, 4) + "****" + accountNumber.substring(accountNumber.length() - 4);
    }

    private String serializeOutboxPayload(Object payload) {
        try {
            return objectMapper.writeValueAsString(payload);
        } catch (Exception ex) {
            throw new IllegalStateException(
                    "Failed to serialize outbox event payload",
                    ex);
        }
    }
}
