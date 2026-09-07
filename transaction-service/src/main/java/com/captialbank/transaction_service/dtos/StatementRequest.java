package com.captialbank.transaction_service.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class StatementRequest {

    @NotBlank(message = "Account number is required")
    private String accountNumber;
    @NotNull(message = " date is required")
    private LocalDateTime fromDate;
    @NotNull(message = " date is required")
    private LocalDateTime toDate;
}
