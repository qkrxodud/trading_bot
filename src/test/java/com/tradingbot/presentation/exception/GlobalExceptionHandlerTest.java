package com.tradingbot.presentation.exception;

import com.tradingbot.domain.exception.InvalidMarketException;
import com.tradingbot.domain.exception.InvalidPositionStateException;
import com.tradingbot.domain.exception.TradingBotNotFoundException;
import com.tradingbot.domain.model.BotPositionState;
import com.tradingbot.presentation.dto.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GlobalExceptionHandlerTest {

    @Mock
    private HttpServletRequest request;

    @InjectMocks
    private GlobalExceptionHandler globalExceptionHandler;

    @BeforeEach
    void setUp() {
        when(request.getRequestURI()).thenReturn("/api/trading-bot/process/KRW-BTC");
    }

    @Test
    @DisplayName("TradingBotNotFoundException을 404 상태코드로 처리한다")
    void shouldHandleTradingBotNotFoundExceptionWith404() {
        // given
        String market = "KRW-BTC";
        TradingBotNotFoundException exception = new TradingBotNotFoundException(market);

        // when
        ResponseEntity<ErrorResponse> response = globalExceptionHandler.handleTradingBotNotFoundException(exception, request);

        // then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getError()).isEqualTo("BOT_NOT_FOUND");
        assertThat(response.getBody().getMessage()).contains("KRW-BTC 종목에 대한 트레이딩 봇이 존재하지 않습니다");
        assertThat(response.getBody().getDetails()).containsKey("market");
        assertThat(response.getBody().getDetails()).containsKey("suggestion");
    }

    @Test
    @DisplayName("InvalidPositionStateException을 409 상태코드로 처리한다")
    void shouldHandleInvalidPositionStateExceptionWith409() {
        // given
        String market = "KRW-BTC";
        BotPositionState position = BotPositionState.NONE;
        String action = "sell";
        InvalidPositionStateException exception = new InvalidPositionStateException(market, position, action);

        // when
        ResponseEntity<ErrorResponse> response = globalExceptionHandler.handleInvalidPositionStateException(exception, request);

        // then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getError()).isEqualTo("INVALID_POSITION_STATE");
        assertThat(response.getBody().getDetails()).containsKey("market");
        assertThat(response.getBody().getDetails()).containsKey("currentPosition");
        assertThat(response.getBody().getDetails()).containsKey("attemptedAction");
    }

    @Test
    @DisplayName("InvalidMarketException을 400 상태코드로 처리한다")
    void shouldHandleInvalidMarketExceptionWith400() {
        // given
        String invalidMarket = "INVALID-MARKET";
        InvalidMarketException exception = new InvalidMarketException(invalidMarket);

        // when
        ResponseEntity<ErrorResponse> response = globalExceptionHandler.handleInvalidMarketException(exception, request);

        // then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getError()).isEqualTo("INVALID_MARKET");
        assertThat(response.getBody().getDetails()).containsKey("providedMarket");
        assertThat(response.getBody().getDetails()).containsKey("suggestion");
    }

    @Test
    @DisplayName("IllegalArgumentException을 400 상태코드로 처리한다")
    void shouldHandleIllegalArgumentExceptionWith400() {
        // given
        IllegalArgumentException exception = new IllegalArgumentException("Invalid argument provided");

        // when
        ResponseEntity<ErrorResponse> response = globalExceptionHandler.handleIllegalArgumentException(exception, request);

        // then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getError()).isEqualTo("INVALID_ARGUMENT");
        assertThat(response.getBody().getMessage()).contains("잘못된 입력값입니다");
    }

    @Test
    @DisplayName("IllegalStateException을 409 상태코드로 처리한다")
    void shouldHandleIllegalStateExceptionWith409() {
        // given
        IllegalStateException exception = new IllegalStateException("Invalid state");

        // when
        ResponseEntity<ErrorResponse> response = globalExceptionHandler.handleIllegalStateException(exception, request);

        // then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getError()).isEqualTo("INVALID_STATE");
        assertThat(response.getBody().getMessage()).contains("현재 상태에서는 해당 작업을 수행할 수 없습니다");
    }

    @Test
    @DisplayName("예상하지 못한 Exception을 500 상태코드로 처리한다")
    void shouldHandleGenericExceptionWith500() {
        // given
        RuntimeException exception = new RuntimeException("Unexpected error");

        // when
        ResponseEntity<ErrorResponse> response = globalExceptionHandler.handleGenericException(exception, request);

        // then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getError()).isEqualTo("INTERNAL_SERVER_ERROR");
        assertThat(response.getBody().getMessage()).contains("시스템에 일시적인 문제가 발생했습니다");
    }

    @Test
    @DisplayName("모든 예외 응답에 요청 URI가 포함된다")
    void shouldIncludeRequestUriInAllExceptionResponses() {
        // given
        String requestUri = "/api/trading-bot/status/KRW-BTC";
        when(request.getRequestURI()).thenReturn(requestUri);

        TradingBotNotFoundException exception = new TradingBotNotFoundException("KRW-BTC");

        // when
        ResponseEntity<ErrorResponse> response = globalExceptionHandler.handleTradingBotNotFoundException(exception, request);

        // then
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getPath()).isEqualTo(requestUri);
    }
}