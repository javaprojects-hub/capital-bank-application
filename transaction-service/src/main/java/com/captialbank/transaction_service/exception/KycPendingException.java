package com.captialbank.transaction_service.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class KycPendingException extends RuntimeException {
    public KycPendingException(String message) {
        super(message);
    }
}
