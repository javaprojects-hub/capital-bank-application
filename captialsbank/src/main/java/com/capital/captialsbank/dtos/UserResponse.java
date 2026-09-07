package com.capital.captialsbank.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
@Data
@AllArgsConstructor
@NoArgsConstructor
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
