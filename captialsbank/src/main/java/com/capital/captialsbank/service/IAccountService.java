package com.capital.captialsbank.service;


import com.capital.captialsbank.constants.Status;
import com.capital.captialsbank.dtos.*;
import java.math.BigDecimal;
import java.util.List;

public interface IAccountService {

    UserResponse createAccount(UserRequest userRequest);
    UserResponse getUserDetailsByMobileNumber(String mobileNumber);
    UserResponse updateUserDetails(UserUpdateRequest userUpdateRequest);
    void markUserAsInactive(String mobileNumber, Status status);
    UserResponse getUserDetailsById(Long id);
    List<UserResponse> getAllUsers();

    UserResponse getUserDetailsByAccountNumber(String accountNumber);
    void updateKycStatus(String mobileNumber, KycStatusRequest kycStatusRequest);
    List<UserResponse> getPendingKycUsers();

    void deposit(String accountNumber, DepositRequest depositRequest);
    BigDecimal withdraw(String accountNumber, WithdrawRequest withdrawRequest);
    CheckBalanceResponse checkBalance(String accountNumber, String password);

    List<UserResponse> findAllUsers(int page, int pageSize);
}
