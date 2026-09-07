package com.capitals.bank.cards_service.dtos;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class ActivateCardRequest {

    @NotNull(message = "pin is required")
    @Pattern(regexp = "\\d{4}" , message = "pin must be 4 digits")
    private String pin;

    @NotNull(message = "cvv is required")
    @Pattern(regexp = "\\d{3,4}" , message = "cvv must be 3 or 4 digits")
    private String cvv;


    private String cvvHash;


}
