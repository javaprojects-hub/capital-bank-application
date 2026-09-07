package com.captialbank.transaction_service.dtos;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;


import java.math.BigDecimal;

@Getter
@NoArgsConstructor
public class TransferRequest {

    @NotBlank(message = "To account number cannot be blank")
    private String toAccountNumber;

    @NotBlank(message = "From account number cannot be blank")
    private String fromAccountNumber;

    @NotNull(message = "Amount cannot be null")
    @Min(value = 1, message = "Amount must be greater than 0")
    private BigDecimal amount;

    @NotBlank(message = "Account type cannot be blank")
    private String accountTyp;

    @NotBlank(message = "Transaction type cannot be blank")
    private String transactionType;

    @NotBlank(message = "Currency cannot be blank")
    private String currency;

    @NotBlank(message = "Remarks cannot be blank")
    private String remarks;

}
