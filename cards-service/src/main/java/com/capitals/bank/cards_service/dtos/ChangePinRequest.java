package com.capitals.bank.cards_service.dtos;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class ChangePinRequest {

    @NotNull(message = "old pin is required")
    @Pattern(regexp = "\\d{4}", message = "current pin must be exactly 4 digits")
    private String currentPin;

    @NotNull(message = "new pin is required")
    @Pattern(regexp = "\\d{4}", message = "new pin must be exactly 4 digits")
    private String newPin;

    @NotNull(message = "confirm new pin is required")
    @Pattern(regexp = "\\d{4}", message = "confirm new pin must be exactly 4 digits")
    private String confirmNewPin;

}
