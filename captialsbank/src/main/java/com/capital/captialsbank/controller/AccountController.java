package com.capital.captialsbank.controller;

import com.capital.captialsbank.apiresponse.ApiResponse;
import com.capital.captialsbank.dtos.*;
import com.capital.captialsbank.service.IAccountService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/accounts")
@Slf4j
public class AccountController {

    private final IAccountService accountService;

    @Autowired
    private AccountContactInfoDetails accountContactInfoDetails;

    @Autowired
    private AccountProperties accountProperties;

    @Value("${build.version}")
    private String buildVersion;

    public AccountController( IAccountService accountService) {
        this.accountService = accountService;
    }

    @PostMapping("/account-creation")
    public ResponseEntity<ApiResponse<UserResponse>> createAccount(
            @Valid @RequestBody UserRequest userRequest) {

        UserResponse response = accountService.createAccount(userRequest);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Account created successfully"));
    }


    @GetMapping("/user-details")
    public ResponseEntity<ApiResponse<UserResponse>> getUserDetails(
            @RequestParam @Pattern(regexp = "^[6-9]\\d{9}$") String mobileNumber) {

        UserResponse response = accountService.getUserDetailsByMobileNumber(mobileNumber);

        return ResponseEntity.ok(
                ApiResponse.success(response, "User fetched successfully")
        );
    }

    @PutMapping("/update")
    public ResponseEntity<ApiResponse<UserResponse>> updateUserDetails(
           @RequestBody @Valid UserUpdateRequest userUpdateRequest) {

        UserResponse response = accountService.updateUserDetails(userUpdateRequest);

        return ResponseEntity.ok(
                ApiResponse.success(response, "User Details updated successfully")
        );
    }

    @PostMapping("/inactive")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<?>>  markUserAsInactive(@RequestParam String mobileNumber, @RequestBody UpdateUserStatusRequest status) {

        accountService.markUserAsInactive(mobileNumber, status.getStatus());

        return ResponseEntity.ok(
                ApiResponse.success(null, "User marked as inactive successfully")
        );


    }

    @GetMapping("/details/{id}")
    public ResponseEntity<ApiResponse<UserResponse>> getUserDetailsById(@PathVariable Long id) {
        UserResponse response = accountService.getUserDetailsById(id);
        if(response != null) {
            return ResponseEntity.ok(
                    ApiResponse.success(response, "User fetched successfully")
            );
        } else {
            return ResponseEntity.ok(
                    ApiResponse.error(HttpStatus.NOT_FOUND.name())
            );
        }
    }

    @GetMapping("/all")
    public ResponseEntity<ApiResponse<List<UserResponse>>> getAllUsersInfo() {
        List<UserResponse> response = accountService.getAllUsers();
        if(response != null) {
            return ResponseEntity.ok(
                    ApiResponse.success(response, "Users fetched successfully")
            );
        }
        return ResponseEntity.ok(
                ApiResponse.error(HttpStatus.NOT_FOUND.name())
        );
    }

    @GetMapping("/info/{accountNumber}")
    public ResponseEntity<ApiResponse<UserResponse>>
    getAccountDetailsByAccountNumber(
            @PathVariable String accountNumber) {

        UserResponse response =
                accountService
                        .getUserDetailsByAccountNumber(accountNumber);

        if(response != null) {

            return ResponseEntity.ok(
                    ApiResponse.success(
                            response,
                            "User fetched successfully"
                    )
            );
        }

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(
                        ApiResponse.error(
                                "Account not found"
                        )
                );
    }

     @PostMapping("/updateKycStatus")
     @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> updateKycStatusByMobileNumber(@RequestParam String mobileNumber, @Valid @RequestBody KycStatusRequest kycStatusRequest) {
        accountService.updateKycStatus(mobileNumber, kycStatusRequest);
        return ResponseEntity.ok(ApiResponse.success(null, "Kyc status updated successfully"));
    }

    @GetMapping("/kycstatuspendinguserdetails")
    public ResponseEntity<ApiResponse<List<UserResponse>>> getAllUsersPendingKycStatus() {
       List<UserResponse> response = accountService.getPendingKycUsers();
       if(response != null) {
           return ResponseEntity.ok(ApiResponse.success(response, "fetched pending kyc users"));
       } else {
           return ResponseEntity.ok(ApiResponse.error(HttpStatus.NOT_FOUND.name()));
       }
    }

    @PostMapping("/deposit")
    public ResponseEntity<ApiResponse<?>> depositAmount(@RequestParam String accountNumber, @Valid @RequestBody DepositRequest amount) {
        accountService.deposit(accountNumber, amount);
        return ResponseEntity.ok(ApiResponse.success(null, " Amount deposited successfully"));
    }

    @PostMapping("/withdraw")
    public ResponseEntity<ApiResponse<?>> withdrawAmount(@RequestParam String accountNumber, @Valid @RequestBody WithdrawRequest withdrawRequest) {
        BigDecimal withdrawAmount = accountService.withdraw(accountNumber, withdrawRequest);
        if (withdrawAmount != null) {
            return ResponseEntity.ok(ApiResponse.success(withdrawAmount, "Amount withdrawn successfully"));
        }
        return ResponseEntity.ok(ApiResponse.error(HttpStatus.BAD_REQUEST.name()));
    }

    @PostMapping("/check-balance")
    public ResponseEntity<ApiResponse<CheckBalanceResponse>> checkBalance(
            @Valid @RequestBody BalanceCheckRequest request) {

      CheckBalanceResponse checkBalance = accountService.checkBalance(
                request.getAccountNumber(),
                request.getPassword()
        );

        return ResponseEntity.ok(
                ApiResponse.success(checkBalance, "Current balance")
        );
    }

    @GetMapping("/build-version")
    public ResponseEntity<ApiResponse<String>> getBuildVersion() {
        return ResponseEntity
                .ok(ApiResponse.success(buildVersion, "Build version"));
    }

    @GetMapping("/contact-info")
    public ResponseEntity<ApiResponse<AccountContactInfoDetails>> getContactInfo() {
        return ResponseEntity.ok(
                ApiResponse.success(accountContactInfoDetails, "Contact info")
        );
    }

    @GetMapping("/bank-details")
    public ResponseEntity<ApiResponse<AccountProperties>> getBankDetails() {
        return ResponseEntity.ok(
                ApiResponse.success(accountProperties, "Bank details")
        );
    }

    @GetMapping("/all-users")
    public ResponseEntity<ApiResponse<List<UserResponse>>> getAllUsers(@RequestParam int page, @RequestParam int pageSize) {
        List<UserResponse> response = accountService.findAllUsers(page, pageSize);
        return ResponseEntity.ok(ApiResponse.success(response, "All users"));
    }
}
