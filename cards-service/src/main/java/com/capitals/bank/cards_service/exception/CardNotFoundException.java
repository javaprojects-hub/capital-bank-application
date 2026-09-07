package com.capitals.bank.cards_service.exception;

import org.springframework.http.HttpStatus;

public class CardNotFoundException extends CardException {

    public CardNotFoundException(String message, HttpStatus httpStatus) {
        super(message, httpStatus);
    }
}
