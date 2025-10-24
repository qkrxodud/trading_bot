package com.tradingbot.application.service;

import com.tradingbot.application.dto.OrderResponse;
import com.tradingbot.domain.model.BotPositionState;
import com.tradingbot.domain.model.TradingBot;
import com.tradingbot.domain.repository.TradingBotRepository;
import com.tradingbot.domain.service.OrderApiHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TradingBotExecutionManagerTest {

    @Mock
    private TradingBotRepository tradingBotRepository;

    @Mock
    private OrderApiHandler orderApiHandler;

    @InjectMocks
    private TradingBotExecutionManager executionManager;

    private static final String MARKET = "KRW-BTC";
    private static final BigDecimal PRICE = new BigDecimal("50000000");
    private static final BigDecimal VOLUME = new BigDecimal("0.001");

    @BeforeEach
    void setUp() {
        reset(tradingBotRepository, orderApiHandler);
    }

    @Test
    @DisplayName("기존 봇이 있으면 기존 봇을 반환한다")
    void shouldReturnExistingBotWhenFound() {
        // given
        TradingBot existingBot = TradingBot.createForMarket(MARKET);
        when(tradingBotRepository.findByMarket(MARKET))
                .thenReturn(Optional.of(existingBot));

        // when
        TradingBot result = executionManager.findOrCreateBot(MARKET);

        // then
        assertThat(result).isEqualTo(existingBot);
        verify(tradingBotRepository, never()).saveOrUpdate(any(TradingBot.class));
    }

    @Test
    @DisplayName("기존 봇이 없으면 새 봇을 생성하고 저장한다")
    void shouldCreateAndSaveNewBotWhenNotFound() {
        // given
        TradingBot newBot = TradingBot.createForMarket(MARKET);
        when(tradingBotRepository.findByMarket(MARKET))
                .thenReturn(Optional.empty());
        when(tradingBotRepository.saveOrUpdate(any(TradingBot.class)))
                .thenReturn(newBot);

        // when
        TradingBot result = executionManager.findOrCreateBot(MARKET);

        // then
        assertThat(result.getMarket()).isEqualTo(MARKET);
        assertThat(result.getPosition()).isEqualTo(BotPositionState.NONE);
        verify(tradingBotRepository, times(1)).saveOrUpdate(any(TradingBot.class));
    }


    @Test
    @DisplayName("매수 주문 트랜잭션 성공 시 봇을 저장한다")
    void shouldSaveBotWhenBuyOrderTransactionSucceeds() {
        // given
        TradingBot bot = TradingBot.createForMarket(MARKET);
        OrderResponse successResponse = OrderResponse.success("order-uuid-123");
        when(orderApiHandler.placeOrder(any())).thenReturn(successResponse);

        // when
        OrderResponse result = executionManager.executeBuyOrderWithTransaction(bot, PRICE, VOLUME);

        // then
        assertThat(result.isSuccess()).isTrue();
        assertThat(result.getUuid()).isEqualTo("order-uuid-123");
        verify(tradingBotRepository, times(1)).saveOrUpdate(any(TradingBot.class));
    }

    @Test
    @DisplayName("매도 주문 트랜잭션 성공 시 봇을 저장한다")
    void shouldSaveBotWhenSellOrderTransactionSucceeds() {
        // given
        TradingBot bot = TradingBot.createForMarket(MARKET);
        TradingBot longBot = bot.executeBuyOrder(PRICE); // 먼저 매수 상태로 만들기
        OrderResponse successResponse = OrderResponse.success("order-uuid-456");
        when(orderApiHandler.placeOrder(any())).thenReturn(successResponse);

        // when
        OrderResponse result = executionManager.executeSellOrderWithTransaction(longBot, PRICE, VOLUME);

        // then
        assertThat(result.isSuccess()).isTrue();
        assertThat(result.getUuid()).isEqualTo("order-uuid-456");
        verify(tradingBotRepository, times(1)).saveOrUpdate(any(TradingBot.class));
    }

    @Test
    @DisplayName("매수 주문 트랜잭션 실패 시에도 봇을 저장한다")
    void shouldSaveBotEvenWhenBuyOrderTransactionFails() {
        // given
        TradingBot bot = TradingBot.createForMarket(MARKET);
        OrderResponse failureResponse = OrderResponse.failure("Order failed");
        when(orderApiHandler.placeOrder(any())).thenReturn(failureResponse);

        // when
        OrderResponse result = executionManager.executeBuyOrderWithTransaction(bot, PRICE, VOLUME);

        // then
        assertThat(result.isFailure()).isTrue();
        assertThat(result.getErrorMessage()).isEqualTo("Order failed");
        verify(tradingBotRepository, times(1)).saveOrUpdate(any(TradingBot.class));
    }

    @Test
    @DisplayName("매도 주문 트랜잭션 실패 시에도 봇을 저장한다")
    void shouldSaveBotEvenWhenSellOrderTransactionFails() {
        // given
        TradingBot bot = TradingBot.createForMarket(MARKET);
        TradingBot longBot = bot.executeBuyOrder(PRICE); // 먼저 매수 상태로 만들기
        OrderResponse failureResponse = OrderResponse.failure("Sell order failed");
        when(orderApiHandler.placeOrder(any())).thenReturn(failureResponse);

        // when
        OrderResponse result = executionManager.executeSellOrderWithTransaction(longBot, PRICE, VOLUME);

        // then
        assertThat(result.isFailure()).isTrue();
        assertThat(result.getErrorMessage()).isEqualTo("Sell order failed");
        verify(tradingBotRepository, times(1)).saveOrUpdate(any(TradingBot.class));
    }

    @Test
    @DisplayName("LONG 포지션이 아닌 상태에서 매도 주문 시 사전 검증으로 실패한다")
    void shouldFailWhenSellOrderWithInvalidPosition() {
        // given
        TradingBot bot = TradingBot.createForMarket(MARKET); // NONE 상태

        // when
        OrderResponse result = executionManager.executeSellOrderWithTransaction(bot, PRICE, VOLUME);

        // then
        assertThat(result.isFailure()).isTrue();
        assertThat(result.getErrorMessage()).isEqualTo("Cannot sell: current position is NONE");
        verify(orderApiHandler, never()).placeOrder(any());
        verify(tradingBotRepository, never()).saveOrUpdate(any(TradingBot.class));
    }

    @Test
    @DisplayName("NONE 포지션이 아닌 상태에서 매수 주문 시 사전 검증으로 실패한다")
    void shouldFailWhenBuyOrderWithInvalidPosition() {
        // given
        TradingBot bot = TradingBot.createForMarket(MARKET);
        TradingBot longBot = bot.executeBuyOrder(PRICE); // LONG 상태로 만들기

        // when
        OrderResponse result = executionManager.executeBuyOrderWithTransaction(longBot, PRICE, VOLUME);

        // then
        assertThat(result.isFailure()).isTrue();
        assertThat(result.getErrorMessage()).isEqualTo("Cannot buy: current position is LONG");
        verify(orderApiHandler, never()).placeOrder(any());
        verify(tradingBotRepository, never()).saveOrUpdate(any(TradingBot.class));
    }
}