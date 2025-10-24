package com.tradingbot.presentation.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * API 에러 응답을 위한 표준 응답 객체
 */
@Getter
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ErrorResponse {

    private final String error;
    private final String message;
    private final int status;
    private final LocalDateTime timestamp;
    private final String path;
    private final Map<String, Object> details;

    public static ErrorResponse of(String errorCode, String message, int status) {
        return ErrorResponse.builder()
                .error(errorCode)
                .message(message)
                .status(status)
                .timestamp(LocalDateTime.now())
                .build();
    }

    public static ErrorResponse of(String errorCode, String message, int status, String path) {
        return ErrorResponse.builder()
                .error(errorCode)
                .message(message)
                .status(status)
                .path(path)
                .timestamp(LocalDateTime.now())
                .build();
    }

    public static ErrorResponse of(String errorCode, String message, int status, Map<String, Object> details) {
        return ErrorResponse.builder()
                .error(errorCode)
                .message(message)
                .status(status)
                .details(details)
                .timestamp(LocalDateTime.now())
                .build();
    }

    public static ErrorResponse of(String errorCode, String message, int status, String path, Map<String, Object> details) {
        return ErrorResponse.builder()
                .error(errorCode)
                .message(message)
                .status(status)
                .path(path)
                .details(details)
                .timestamp(LocalDateTime.now())
                .build();
    }
}