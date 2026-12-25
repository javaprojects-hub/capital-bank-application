package com.hybridpayment.payment.dto;

import java.math.BigDecimal;

import com.hybridpayment.payment.enums.PaymentMethod;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record PaymentRequest(

    @NotBlank @Size(max = 20) String idempotencyKey,
    @NotBlank @Size(max = 50) String customerId,
    @NotBlank @Size(max = 50) String merchantId,
    @NotNull @DecimalMin("0.01") @Digits(integer = 17, fraction = 2) BigDecimal amount,
    @NotBlank @Pattern(regexp = "[A-Z]{3}") String currency,
    @NotNull PaymentMethod paymentMethod,
    @Size(max = 255) String description

) {
} 
