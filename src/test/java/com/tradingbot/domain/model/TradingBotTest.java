package com.tradingbot.domain.model;

import com.tradingbot.application.dto.OrderResponse;
import com.tradingbot.domain.exception.InvalidMarketException;
import com.tradingbot.domain.exception.InvalidPositionStateException;
import com.tradingbot.fake.FakeOrderApiHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Objects;

import static org.assertj.core.api.Assertions.*;

class TradingBotTest {

    private FakeOrderApiHandler orderApiHandler;

    @BeforeEach
    void setUp() {
        orderApiHandler = new FakeOrderApiHandler();
    }

    @Test
    @DisplayName("새로운 트레이딩 봇은 포지션이 없는 상태로 시작한다")
    void shouldCreateBotWithNoneState() {
        // given & when
        TradingBot bot = TradingBot.createForMarket("KRW-BTC");

        // then
        assertThat(bot.getMarket()).isEqualTo("KRW-BTC");
        assertThat(bot.getPosition()).isEqualTo(BotPositionState.NONE);
        assertThat(bot.getLastOrderPrice()).isNull();
        assertThat(bot.getCreatedAt()).isNotNull();
        assertThat(bot.getUpdatedAt()).isNotNull();
    }

    @Test
    @DisplayName("대상 종목이 지정되지 않으면 트레이딩 봇을 생성할 수 없다")
    void shouldThrowExceptionWhenMarketIsNull() {
        // given & when & then
        assertThatThrownBy(() -> TradingBot.createForMarket(null))
                .isInstanceOf(InvalidMarketException.class);
    }

    @Test
    @DisplayName("빈 종목 코드로는 트레이딩 봇을 생성할 수 없다")
    void shouldThrowExceptionWhenMarketIsEmpty() {
        // given & when & then
        assertThatThrownBy(() -> TradingBot.createForMarket(""))
                .isInstanceOf(InvalidMarketException.class);
    }

    @Test
    @DisplayName("포지션이 없는 상태에서 매수 주문을 실행하여 LONG 포지션을 보유할 수 있다")
    void shouldExecuteBuyOrderFromNoneState() {
        // given
        TradingBot bot = TradingBot.createForMarket("KRW-BTC");
        double price = 50000.0;

        // when
        TradingBot updatedBot = bot.executeBuyOrder(price);

        // then
        assertThat(updatedBot.getPosition()).isEqualTo(BotPositionState.LONG);
        assertThat(updatedBot.getLastOrderPrice()).isEqualTo(java.math.BigDecimal.valueOf(price));
        assertThat(updatedBot.canBuy()).isFalse();
        assertThat(updatedBot.canSell()).isTrue();
        // 원본 봇은 변경되지 않음
        assertThat(bot.getPosition()).isEqualTo(BotPositionState.NONE);
    }

    @Test
    @DisplayName("LONG 포지션을 보유한 상태에서 매도 주문을 실행하여 포지션을 정리할 수 있다")
    void shouldExecuteSellOrderFromLongState() {
        // given
        TradingBot bot = TradingBot.createForMarket("KRW-BTC");
        TradingBot longBot = bot.executeBuyOrder(50000.0);
        double sellPrice = 51000.0;

        // when
        TradingBot updatedBot = longBot.executeSellOrder(sellPrice);

        // then
        assertThat(updatedBot.getPosition()).isEqualTo(BotPositionState.NONE);
        assertThat(updatedBot.getLastOrderPrice()).isEqualTo(java.math.BigDecimal.valueOf(sellPrice));
        assertThat(updatedBot.canBuy()).isTrue();
        assertThat(updatedBot.canSell()).isFalse();
    }

    @Test
    @DisplayName("이미 LONG 포지션을 보유한 상태에서는 추가 매수 주문을 실행할 수 없다")
    void shouldThrowExceptionWhenBuyFromLongState() {
        // given
        TradingBot bot = TradingBot.createForMarket("KRW-BTC");
        TradingBot longBot = bot.executeBuyOrder(50000.0);

        // when & then
        assertThatThrownBy(() -> longBot.executeBuyOrder(51000.0))
                .isInstanceOf(InvalidPositionStateException.class);
    }

    @Test
    @DisplayName("포지션이 없는 상태에서는 매도 주문을 실행할 수 없다")
    void shouldThrowExceptionWhenSellFromNoneState() {
        // given
        TradingBot bot = TradingBot.createForMarket("KRW-BTC");

        // when & then
        assertThatThrownBy(() -> bot.executeSellOrder(50000.0))
                .isInstanceOf(InvalidPositionStateException.class);
    }

    @Test
    @DisplayName("거래소 API를 통한 매수 주문이 성공하면 포지션이 LONG으로 업데이트된다")
    void shouldUpdateStateWhenBuyOrderApiSucceeds() {
        // given
        TradingBot bot = TradingBot.createForMarket("KRW-BTC");
        orderApiHandler.changeToSuccessMode();
        BigDecimal price = BigDecimal.valueOf(50000);
        BigDecimal volume = BigDecimal.valueOf(0.01);

        // when
        TradingBot.OrderExecutionResult result = bot.executeBuyOrderWithApi(orderApiHandler, price, volume);

        // then
        assertThat(result.getResponse().isSuccess()).isTrue();
        assertThat(result.getUpdatedBot().getPosition()).isEqualTo(BotPositionState.LONG);
        assertThat(result.getUpdatedBot().getLastOrderPrice()).isEqualTo(price);
        assertThat(result.getUpdatedBot().canBuy()).isFalse();
        assertThat(result.getUpdatedBot().canSell()).isTrue();
        // 원본 봇은 변경되지 않음
        assertThat(bot.getPosition()).isEqualTo(BotPositionState.NONE);
    }

    @Test
    @DisplayName("거래소 API를 통한 매수 주문이 실패하면 포지션 상태를 변경하지 않는다")
    void shouldKeepStateWhenBuyOrderApiFails() {
        // given
        TradingBot bot = TradingBot.createForMarket("KRW-BTC");
        orderApiHandler.changeToFailureMode();
        BigDecimal price = BigDecimal.valueOf(50000);
        BigDecimal volume = BigDecimal.valueOf(0.01);

        // when
        TradingBot.OrderExecutionResult result = bot.executeBuyOrderWithApi(orderApiHandler, price, volume);

        // then
        assertThat(result.getResponse().isFailure()).isTrue();
        assertThat(result.getUpdatedBot().getPosition()).isEqualTo(BotPositionState.NONE);
        assertThat(result.getUpdatedBot().getLastOrderPrice()).isNull();
        assertThat(result.getUpdatedBot().canBuy()).isTrue();
        assertThat(result.getUpdatedBot().canSell()).isFalse();
    }

    @Test
    @DisplayName("거래소 API를 통한 매도 주문이 성공하면 포지션이 NONE으로 업데이트된다")
    void shouldUpdateStateWhenSellOrderApiSucceeds() {
        // given
        TradingBot bot = TradingBot.createForMarket("KRW-BTC");
        TradingBot longBot = bot.executeBuyOrder(BigDecimal.valueOf(50000)); // 먼저 매수
        orderApiHandler.changeToSuccessMode();
        BigDecimal price = BigDecimal.valueOf(55000);
        BigDecimal volume = BigDecimal.valueOf(0.01);

        // when
        TradingBot.OrderExecutionResult result = longBot.executeSellOrderWithApi(orderApiHandler, price, volume);

        // then
        assertThat(result.getResponse().isSuccess()).isTrue();
        assertThat(result.getUpdatedBot().getPosition()).isEqualTo(BotPositionState.NONE);
        assertThat(result.getUpdatedBot().getLastOrderPrice()).isEqualTo(price);
        assertThat(result.getUpdatedBot().canBuy()).isTrue();
        assertThat(result.getUpdatedBot().canSell()).isFalse();
    }

    @Test
    @DisplayName("거래소 API를 통한 매도 주문이 실패하면 포지션 상태를 변경하지 않는다")
    void shouldKeepStateWhenSellOrderApiFails() {
        // given
        TradingBot bot = TradingBot.createForMarket("KRW-BTC");
        BigDecimal buyPrice = BigDecimal.valueOf(50000);
        TradingBot longBot = bot.executeBuyOrder(buyPrice); // 먼저 매수
        orderApiHandler.changeToFailureMode();
        BigDecimal sellPrice = BigDecimal.valueOf(55000);
        BigDecimal volume = BigDecimal.valueOf(0.01);

        // when
        TradingBot.OrderExecutionResult result = longBot.executeSellOrderWithApi(orderApiHandler, sellPrice, volume);

        // then
        assertThat(result.getResponse().isFailure()).isTrue();
        assertThat(result.getUpdatedBot().getPosition()).isEqualTo(BotPositionState.LONG);
        assertThat(result.getUpdatedBot().getLastOrderPrice()).isEqualTo(buyPrice);
        assertThat(result.getUpdatedBot().canBuy()).isFalse();
        assertThat(result.getUpdatedBot().canSell()).isTrue();
    }

    @Test
    @DisplayName("이미 LONG 포지션을 보유한 상태에서 API 매수 주문을 시도하면 예외가 발생한다")
    void shouldThrowExceptionWhenBuyOrderApiFromLongState() {
        // given
        TradingBot bot = TradingBot.createForMarket("KRW-BTC");
        TradingBot longBot = bot.executeBuyOrder(BigDecimal.valueOf(50000));
        BigDecimal price = BigDecimal.valueOf(51000);
        BigDecimal volume = BigDecimal.valueOf(0.01);

        // when & then
        assertThatThrownBy(() -> longBot.executeBuyOrderWithApi(orderApiHandler, price, volume))
                .isInstanceOf(InvalidPositionStateException.class);
    }

    @Test
    @DisplayName("포지션이 없는 상태에서 API 매도 주문을 시도하면 예외가 발생한다")
    void shouldThrowExceptionWhenSellOrderApiFromNoneState() {
        // given
        TradingBot bot = TradingBot.createForMarket("KRW-BTC");
        BigDecimal price = BigDecimal.valueOf(50000);
        BigDecimal volume = BigDecimal.valueOf(0.01);

        // when & then
        assertThatThrownBy(() -> bot.executeSellOrderWithApi(orderApiHandler, price, volume))
                .isInstanceOf(InvalidPositionStateException.class);
    }
}