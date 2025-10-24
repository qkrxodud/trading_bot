package com.tradingbot.domain.exception;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class TradingBotNotFoundExceptionTest {

    @Test
    @DisplayName("마켓 정보로 트레이딩 봇 미발견 예외를 생성한다")
    void shouldCreateTradingBotNotFoundExceptionWithMarket() {
        // given
        String market = "KRW-BTC";

        // when
        TradingBotNotFoundException exception = new TradingBotNotFoundException(market);

        // then
        assertThat(exception.getMessage()).contains("Trading bot not found for the specified market: KRW-BTC");
        assertThat(exception.getErrorCode()).isEqualTo("BOT_NOT_FOUND");
        assertThat(exception.getMarket()).isEqualTo(market);
    }

    @Test
    @DisplayName("사용자 친화적인 메시지를 한글로 제공한다")
    void shouldProvideUserFriendlyMessageInKorean() {
        // given
        String market = "KRW-ETH";
        TradingBotNotFoundException exception = new TradingBotNotFoundException(market);

        // when
        String userFriendlyMessage = exception.getUserFriendlyMessage();

        // then
        assertThat(userFriendlyMessage).contains("KRW-ETH 종목에 대한 트레이딩 봇이 존재하지 않습니다");
        assertThat(userFriendlyMessage).contains("먼저 봇을 생성해주세요");
    }

    @Test
    @DisplayName("TradingBotException을 상속받는다")
    void shouldExtendTradingBotException() {
        // given
        TradingBotNotFoundException exception = new TradingBotNotFoundException("KRW-BTC");

        // when & then
        assertThat(exception).isInstanceOf(TradingBotException.class);
    }

    @Test
    @DisplayName("다양한 마켓 코드에 대해 올바른 메시지를 생성한다")
    void shouldCreateCorrectMessageForVariousMarkets() {
        // given
        String[] markets = {"KRW-BTC", "KRW-ETH", "KRW-XRP", "USDT-BTC"};

        for (String market : markets) {
            // when
            TradingBotNotFoundException exception = new TradingBotNotFoundException(market);

            // then
            assertThat(exception.getMessage()).contains(market);
            assertThat(exception.getUserFriendlyMessage()).contains(market + " 종목에 대한 트레이딩 봇이 존재하지 않습니다");
            assertThat(exception.getMarket()).isEqualTo(market);
        }
    }
}