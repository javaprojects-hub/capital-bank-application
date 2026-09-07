package com.captialbank.transaction_service.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
public class ErrorResponse {

    private int statusCode;
    private String message;
    private String error;
    private String path;
    private LocalDateTime timestamp;

    private List<String> validationErrors;
}
