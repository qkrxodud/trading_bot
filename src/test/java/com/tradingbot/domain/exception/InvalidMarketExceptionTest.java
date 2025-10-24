package com.tradingbot.domain.exception;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class InvalidMarketExceptionTest {

    @Test
    @DisplayName("null 마켓으로 예외를 생성한다")
    void shouldCreateInvalidMarketExceptionWithNullMarket() {
        // given
        String nullMarket = null;

        // when
        InvalidMarketException exception = new InvalidMarketException(nullMarket);

        // then
        assertThat(exception.getMessage()).contains("Invalid market format or null value provided: null");
        assertThat(exception.getErrorCode()).isEqualTo("INVALID_MARKET");
        assertThat(exception.getProvidedMarket()).isNull();
        assertThat(exception.getUserFriendlyMessage()).contains("거래 종목이 지정되지 않았습니다");
    }

    @Test
    @DisplayName("빈 문자열 마켓으로 예외를 생성한다")
    void shouldCreateInvalidMarketExceptionWithEmptyMarket() {
        // given
        String emptyMarket = "   ";

        // when
        InvalidMarketException exception = new InvalidMarketException(emptyMarket);

        // then
        assertThat(exception.getMessage()).contains("Invalid market format or null value provided");
        assertThat(exception.getProvidedMarket()).isEqualTo(emptyMarket);
        assertThat(exception.getUserFriendlyMessage()).contains("거래 종목 코드가 비어있습니다");
        assertThat(exception.getUserFriendlyMessage()).contains("(예: KRW-BTC)");
    }

    @Test
    @DisplayName("잘못된 형식의 마켓으로 예외를 생성한다")
    void shouldCreateInvalidMarketExceptionWithInvalidFormat() {
        // given
        String invalidMarket = "INVALID-FORMAT-123";

        // when
        InvalidMarketException exception = new InvalidMarketException(invalidMarket);

        // then
        assertThat(exception.getMessage()).contains("Invalid market format or null value provided: INVALID-FORMAT-123");
        assertThat(exception.getProvidedMarket()).isEqualTo(invalidMarket);
        assertThat(exception.getUserFriendlyMessage()).contains("유효하지 않은 종목 코드입니다: INVALID-FORMAT-123");
        assertThat(exception.getUserFriendlyMessage()).contains("KRW-BTC");
    }

    @Test
    @DisplayName("TradingBotException을 상속받는다")
    void shouldExtendTradingBotException() {
        // given
        InvalidMarketException exception = new InvalidMarketException("INVALID");

        // when & then
        assertThat(exception).isInstanceOf(TradingBotException.class);
    }
}