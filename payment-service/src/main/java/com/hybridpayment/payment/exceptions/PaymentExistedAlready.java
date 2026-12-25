package com.hybridpayment.payment.exceptions;


import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value = HttpStatus.CONFLICT, reason = "Payment already exists")
public class PaymentExistedAlready extends BusinessException {

    public PaymentExistedAlready(String message, HttpStatus httpStatus, String errorCode) {
        super(message, httpStatus, errorCode);
    }

    
}
