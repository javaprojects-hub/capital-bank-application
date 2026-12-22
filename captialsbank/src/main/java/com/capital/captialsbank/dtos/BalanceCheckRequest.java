package com.capital.captialsbank.dtos;

import lombok.Data;
import jakarta.validation.constraints.NotBlank;

@Data
public class BalanceCheckRequest {

    @NotBlank(message = "Account number is required")
    private String accountNumber;
    @NotBlank(message = "Password is required")
    private String password;
}
