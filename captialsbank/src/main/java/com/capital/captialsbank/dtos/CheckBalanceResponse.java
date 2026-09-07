package com.capital.captialsbank.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class CheckBalanceResponse {

    private String accountNumber;

    private double balance;

    private LocalDateTime getDate;
}
