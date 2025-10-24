package com.tradingbot.domain.exception;

import com.tradingbot.domain.model.BotPositionState;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class InvalidPositionStateExceptionTest {

    @Test
    @DisplayName("매수 액션에서 잘못된 포지션 상태 예외를 생성한다")
    void shouldCreateInvalidPositionExceptionForBuyAction() {
        // given
        String market = "KRW-BTC";
        BotPositionState currentPosition = BotPositionState.LONG;
        String action = "buy";

        // when
        InvalidPositionStateException exception = new InvalidPositionStateException(market, currentPosition, action);

        // then
        assertThat(exception.getMessage()).contains("Invalid position state for buy action");
        assertThat(exception.getMessage()).contains("current position is LONG");
        assertThat(exception.getMessage()).contains("KRW-BTC");
        assertThat(exception.getErrorCode()).isEqualTo("INVALID_POSITION_STATE");
        assertThat(exception.getMarket()).isEqualTo(market);
        assertThat(exception.getCurrentPosition()).isEqualTo(currentPosition);
        assertThat(exception.getAttemptedAction()).isEqualTo(action);
    }

    @Test
    @DisplayName("매도 액션에서 잘못된 포지션 상태 예외를 생성한다")
    void shouldCreateInvalidPositionExceptionForSellAction() {
        // given
        String market = "KRW-ETH";
        BotPositionState currentPosition = BotPositionState.NONE;
        String action = "sell";

        // when
        InvalidPositionStateException exception = new InvalidPositionStateException(market, currentPosition, action);

        // then
        assertThat(exception.getMessage()).contains("Invalid position state for sell action");
        assertThat(exception.getMessage()).contains("current position is NONE");
        assertThat(exception.getMessage()).contains("KRW-ETH");
        assertThat(exception.getUserFriendlyMessage()).contains("매도할 수 없습니다");
    }

    @Test
    @DisplayName("사용자 친화적인 메시지를 한글로 제공한다")
    void shouldProvideUserFriendlyMessageInKorean() {
        // given
        InvalidPositionStateException buyException = new InvalidPositionStateException("KRW-BTC", BotPositionState.LONG, "buy");
        InvalidPositionStateException sellException = new InvalidPositionStateException("KRW-BTC", BotPositionState.NONE, "sell");

        // when & then
        assertThat(buyException.getUserFriendlyMessage()).contains("이미 매수 포지션");
        assertThat(buyException.getUserFriendlyMessage()).contains("추가 매수할 수 없습니다");

        assertThat(sellException.getUserFriendlyMessage()).contains("매도할 수 없습니다");
        assertThat(sellException.getUserFriendlyMessage()).contains("보유한 포지션이 없어");
    }
}