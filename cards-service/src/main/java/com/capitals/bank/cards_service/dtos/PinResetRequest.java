package com.capitals.bank.cards_service.dtos;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class PinResetRequest {

    @NotNull(message = "New PIN is required")
    @Pattern(regexp = "\\d{4}", message = "PIN must be 4 digits")
    private String newPin;

}
