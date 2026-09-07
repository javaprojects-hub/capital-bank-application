package com.capital.captialsbank.dtos;

import lombok.Data;

@Data
public class BalanceCheckRequest {

    private String accountNumber;
    private String password;
}
