package com.capital.captialsbank.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@Builder
public class ErrorResponseDto {
    private int code;
    private String message;
    private String status;
    private String path;
    private LocalDateTime timestamp;
}
