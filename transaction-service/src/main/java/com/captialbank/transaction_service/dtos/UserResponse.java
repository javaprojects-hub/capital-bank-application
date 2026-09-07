package com.captialbank.transaction_service.dtos;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

@Data
public class UserResponse {

    private String firstName;
    private String lastName;

    private String mobileNumber;
    private String email;

    private String status;
    private String role;
    private String kycStatus;

    private LocalDateTime createdAt;

    // Optional (only if needed)
    private List<AccountResponse> accounts;
}
