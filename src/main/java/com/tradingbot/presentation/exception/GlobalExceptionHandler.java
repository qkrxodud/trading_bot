package com.tradingbot.presentation.exception;

import com.tradingbot.domain.exception.InvalidMarketException;
import com.tradingbot.domain.exception.InvalidPositionStateException;
import com.tradingbot.domain.exception.TradingBotException;
import com.tradingbot.domain.exception.TradingBotNotFoundException;
import com.tradingbot.presentation.dto.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.HashMap;
import java.util.Map;

/**
 * 전역 예외 처리 핸들러
 * 트레이딩 봇 관련 예외들을 사용자 친화적인 응답으로 변환합니다
 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    /**
     * 트레이딩 봇 관련 모든 예외의 기본 처리
     */
    @ExceptionHandler(TradingBotException.class)
    public ResponseEntity<ErrorResponse> handleTradingBotException(TradingBotException ex, HttpServletRequest request) {
        log.warn("Trading bot exception occurred: {}", ex.getMessage(), ex);

        ErrorResponse errorResponse = ErrorResponse.of(
                ex.getErrorCode(),
                ex.getUserFriendlyMessage(),
                HttpStatus.BAD_REQUEST.value(),
                request.getRequestURI()
        );

        return ResponseEntity.badRequest().body(errorResponse);
    }

    /**
     * 트레이딩 봇을 찾을 수 없는 경우 (404 처리)
     */
    @ExceptionHandler(TradingBotNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleTradingBotNotFoundException(TradingBotNotFoundException ex, HttpServletRequest request) {
        log.warn("Trading bot not found: {}", ex.getMessage());

        Map<String, Object> details = new HashMap<>();
        details.put("market", ex.getMarket());
        details.put("suggestion", "먼저 POST /api/trading-bot/initialize/" + ex.getMarket() + " 를 호출하여 봇을 생성해주세요.");

        ErrorResponse errorResponse = ErrorResponse.of(
                ex.getErrorCode(),
                ex.getUserFriendlyMessage(),
                HttpStatus.NOT_FOUND.value(),
                request.getRequestURI(),
                details
        );

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(errorResponse);
    }

    /**
     * 잘못된 포지션 상태 예외 처리
     */
    @ExceptionHandler(InvalidPositionStateException.class)
    public ResponseEntity<ErrorResponse> handleInvalidPositionStateException(InvalidPositionStateException ex, HttpServletRequest request) {
        log.warn("Invalid position state: {}", ex.getMessage());

        Map<String, Object> details = new HashMap<>();
        details.put("market", ex.getMarket());
        details.put("currentPosition", ex.getCurrentPosition());
        details.put("attemptedAction", ex.getAttemptedAction());

        ErrorResponse errorResponse = ErrorResponse.of(
                ex.getErrorCode(),
                ex.getUserFriendlyMessage(),
                HttpStatus.CONFLICT.value(),
                request.getRequestURI(),
                details
        );

        return ResponseEntity.status(HttpStatus.CONFLICT).body(errorResponse);
    }

    /**
     * 잘못된 마켓 정보 예외 처리
     */
    @ExceptionHandler(InvalidMarketException.class)
    public ResponseEntity<ErrorResponse> handleInvalidMarketException(InvalidMarketException ex, HttpServletRequest request) {
        log.warn("Invalid market provided: {}", ex.getMessage());

        Map<String, Object> details = new HashMap<>();
        details.put("providedMarket", ex.getProvidedMarket());
        details.put("suggestion", "KRW-BTC, KRW-ETH와 같은 형식으로 종목 코드를 입력해주세요.");

        ErrorResponse errorResponse = ErrorResponse.of(
                ex.getErrorCode(),
                ex.getUserFriendlyMessage(),
                HttpStatus.BAD_REQUEST.value(),
                request.getRequestURI(),
                details
        );

        return ResponseEntity.badRequest().body(errorResponse);
    }

    /**
     * 일반적인 IllegalArgumentException 처리
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgumentException(IllegalArgumentException ex, HttpServletRequest request) {
        log.warn("Invalid argument provided: {}", ex.getMessage());

        ErrorResponse errorResponse = ErrorResponse.of(
                "INVALID_ARGUMENT",
                "잘못된 입력값입니다: " + ex.getMessage(),
                HttpStatus.BAD_REQUEST.value(),
                request.getRequestURI()
        );

        return ResponseEntity.badRequest().body(errorResponse);
    }

    /**
     * 일반적인 IllegalStateException 처리
     */
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ErrorResponse> handleIllegalStateException(IllegalStateException ex, HttpServletRequest request) {
        log.warn("Invalid state exception: {}", ex.getMessage());

        ErrorResponse errorResponse = ErrorResponse.of(
                "INVALID_STATE",
                "현재 상태에서는 해당 작업을 수행할 수 없습니다: " + ex.getMessage(),
                HttpStatus.CONFLICT.value(),
                request.getRequestURI()
        );

        return ResponseEntity.status(HttpStatus.CONFLICT).body(errorResponse);
    }

    /**
     * 예상하지 못한 모든 예외 처리
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(Exception ex, HttpServletRequest request) {
        log.error("Unexpected error occurred", ex);

        ErrorResponse errorResponse = ErrorResponse.of(
                "INTERNAL_SERVER_ERROR",
                "시스템에 일시적인 문제가 발생했습니다. 잠시 후 다시 시도해주세요.",
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                request.getRequestURI()
        );

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
    }

}