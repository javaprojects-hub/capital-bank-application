package com.captialbank.transaction_service.exception;


import com.captialbank.transaction_service.constants.ErrorCode;
import com.captialbank.transaction_service.dtos.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;

import java.time.LocalDateTime;
import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {


    @ExceptionHandler(TransactionLimitExceededException.class)
    public ResponseEntity<ErrorResponse> handleTransactionLimitExceeded(TransactionLimitExceededException transactionLimitExceededException,
                                                                        WebRequest webRequest) {
        ErrorResponse errorResponse = ErrorResponse.builder()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .message(transactionLimitExceededException.getMessage())
                .error(ErrorCode.TRANSACTION_LIMIT_EXCEEDED.toString())
                .path(webRequest.getContextPath())
                .timestamp(LocalDateTime.now())
                .build();
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(KycPendingException.class)
    public ResponseEntity<ErrorResponse> handleKycPending(KycPendingException ex,
                                                                        WebRequest webRequest) {
        ErrorResponse errorResponse = ErrorResponse.builder()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .message(ex.getMessage())
                .error(ErrorCode.TRANSACTION_LIMIT_EXCEEDED.toString())
                .path(webRequest.getDescription(false))
                .timestamp(LocalDateTime.now())
                .build();
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(DuplicateResourceException.class)
    public ResponseEntity<ErrorResponse> handleDuplicateResource(DuplicateResourceException ex,
                                                          WebRequest webRequest) {
        ErrorResponse errorResponse = ErrorResponse.builder()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .message(ex.getMessage())
                .error(ErrorCode.TRANSACTION_LIMIT_EXCEEDED.toString())
                .path(webRequest.getDescription(false))
                .timestamp(LocalDateTime.now())
                .build();
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }



    /*
     * Field Validation
     *
     * */

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleMethodArgumentNotValidException
            (MethodArgumentNotValidException validationException, WebRequest webRequest) {

        List<String> validationErrors = validationException.getBindingResult().getFieldErrors()
                .stream().map(error -> error.getDefaultMessage()).toList();

        ErrorResponse errorResponse = ErrorResponse.builder()
                .statusCode(HttpStatus.BAD_REQUEST.value())
                .message(validationException.getMessage())
                .error(ErrorCode.VALIDATION_FAILED.toString())
                .path(webRequest.getContextPath())
                .timestamp(LocalDateTime.now())
                .validationErrors(validationErrors)
                .build();
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);


    }

    /*
     *  Handles the root exceptions
     *
     * */

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleException(Exception exception, WebRequest webRequest) {

        ErrorResponse errorResponse = ErrorResponse.builder()
                .statusCode(HttpStatus.INTERNAL_SERVER_ERROR.value())
                .message(exception.getMessage())
                .error(ErrorCode.INTERNAL_SERVER_ERROR.toString())
                .path(webRequest.getContextPath())
                .timestamp(LocalDateTime.now())
                .build();
        return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
    }


}
