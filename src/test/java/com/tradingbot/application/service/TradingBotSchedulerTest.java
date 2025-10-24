package com.tradingbot.application.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TradingBotSchedulerTest {

    @Mock
    private TradingService tradingService;

    @InjectMocks
    private TradingBotScheduler tradingBotScheduler;

    private static final String DEFAULT_MARKET = "KRW-BTC";

    @BeforeEach
    void setUp() {
        reset(tradingService);
    }

    @Test
    @DisplayName("스케줄러가 정해진 시간에 트레이딩 전략을 실행한다")
    void shouldExecuteTradingStrategyWhenScheduled() {
        // given
        when(tradingService.processTradingSignal(DEFAULT_MARKET))
                .thenReturn(Mono.empty());

        // when
        tradingBotScheduler.executeTradingStrategy();

        // then
        verify(tradingService, times(1)).processTradingSignal(DEFAULT_MARKET);
    }

    @Test
    @DisplayName("트레이딩 서비스에서 에러가 발생해도 스케줄러는 계속 실행된다")
    void shouldContinueWhenTradingServiceThrowsError() {
        // given
        RuntimeException exception = new RuntimeException("Trading service error");
        when(tradingService.processTradingSignal(DEFAULT_MARKET))
                .thenReturn(Mono.error(exception));

        // when
        tradingBotScheduler.executeTradingStrategy();

        // then
        verify(tradingService, times(1)).processTradingSignal(DEFAULT_MARKET);
        // 에러가 발생해도 스케줄러는 정상적으로 실행되어야 함
    }

    @Test
    @DisplayName("스케줄러는 KRW-BTC 마켓에 대해서만 트레이딩 전략을 실행한다")
    void shouldExecuteForDefaultMarketOnly() {
        // given
        when(tradingService.processTradingSignal(DEFAULT_MARKET))
                .thenReturn(Mono.empty());

        // when
        tradingBotScheduler.executeTradingStrategy();

        // then
        verify(tradingService, times(1)).processTradingSignal(DEFAULT_MARKET);
        verify(tradingService, never()).processTradingSignal("KRW-ETH");
        verify(tradingService, never()).processTradingSignal("KRW-XRP");
    }
}