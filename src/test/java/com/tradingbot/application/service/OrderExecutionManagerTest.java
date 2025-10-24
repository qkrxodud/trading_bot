package com.tradingbot.application.service;

import com.tradingbot.application.dto.OrderResponse;
import com.tradingbot.domain.model.TradingBot;
import com.tradingbot.fake.FakeOrderApiHandler;
import com.tradingbot.fake.FakeTradingBotRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.*;

class OrderExecutionManagerTest {

    private TradingBotExecutionManager orderExecutionManager;
    private FakeTradingBotRepository tradingBotRepository;
    private FakeOrderApiHandler orderApiHandler;

    @BeforeEach
    void setUp() {
        tradingBotRepository = new FakeTradingBotRepository();
        orderApiHandler = new FakeOrderApiHandler();
        orderExecutionManager = new TradingBotExecutionManager(tradingBotRepository, orderApiHandler);
    }

    @Test
    @DisplayName("새로운 종목에 대해 트레이딩 봇을 처음 생성하여 반환한다")
    void shouldCreateNewBotWhenNotExists() {
        // given
        String market = "KRW-BTC";

        // when
        TradingBot bot = orderExecutionManager.findOrCreateBot(market);

        // then
        assertThat(bot).isNotNull();
        assertThat(bot.getMarket()).isEqualTo(market);
        assertThat(bot.getPosition().isNone()).isTrue();
        assertThat(tradingBotRepository.count()).isEqualTo(1);
    }

    @Test
    @DisplayName("이미 운영 중인 종목에 대해서는 기존 트레이딩 봇을 반환한다")
    void shouldReturnExistingBotWhenExists() {
        // given
        String market = "KRW-BTC";
        TradingBot existingBot = TradingBot.createForMarket(market);
        TradingBot updatedBot = existingBot.executeBuyOrder(BigDecimal.valueOf(50000));
        tradingBotRepository.saveOrUpdate(updatedBot);

        // when
        TradingBot foundBot = orderExecutionManager.findOrCreateBot(market);

        // then
        assertThat(foundBot).isNotNull();
        assertThat(foundBot.getMarket()).isEqualTo(market);
        assertThat(foundBot.getPosition().isLong()).isTrue();
        assertThat(tradingBotRepository.count()).isEqualTo(1); // 새로 생성되지 않음
    }


    @Test
    @DisplayName("데이터베이스 작업을 트랜잭션 범위 내에서 안전하게 수행한다")
    void shouldPerformDatabaseOperationsWithinTransaction() {
        // given
        String market = "KRW-BTC";

        // when - 봇 생성 (트랜잭션 적용)
        TradingBot bot = orderExecutionManager.findOrCreateBot(market);

        // then - 데이터베이스에 저장됨
        assertThat(tradingBotRepository.findByMarket(market)).isPresent();

        // then - 봇이 정상적으로 생성됨
        assertThat(bot.getMarket()).isEqualTo(market);
        assertThat(bot.getPosition().isNone()).isTrue();
    }

    @Test
    @DisplayName("매수 주문이 성공하면 API 호출과 데이터베이스 업데이트가 원자적으로 실행된다")
    void shouldExecuteBuyOrderAtomically() {
        // given
        String market = "KRW-BTC";
        TradingBot bot = TradingBot.createForMarket(market);
        tradingBotRepository.saveOrUpdate(bot);

        orderApiHandler.changeToSuccessMode();

        // when
        OrderResponse response = orderExecutionManager.executeBuyOrderWithTransaction(
                bot,
                BigDecimal.valueOf(50000),
                BigDecimal.valueOf(0.01)
        );

        // then
        assertThat(response.isSuccess()).isTrue();
        TradingBot updatedBot = tradingBotRepository.findByMarket(market).orElseThrow();
        assertThat(updatedBot.getPosition().isLong()).isTrue();
        assertThat(updatedBot.getLastOrderPrice()).isEqualTo(BigDecimal.valueOf(50000));
        assertThat(orderApiHandler.getOrderHistory()).hasSize(1);
    }

    @Test
    @DisplayName("매수 주문이 실패하면 데이터베이스 상태를 변경하지 않는다")
    void shouldKeepStateWhenBuyOrderFails() {
        // given
        String market = "KRW-BTC";
        TradingBot bot = TradingBot.createForMarket(market);
        tradingBotRepository.saveOrUpdate(bot);

        orderApiHandler.changeToFailureMode();

        // when
        OrderResponse response = orderExecutionManager.executeBuyOrderWithTransaction(
                bot,
                BigDecimal.valueOf(50000),
                BigDecimal.valueOf(0.01)
        );

        // then - API 실패로 인해 봇 상태가 변경되지 않음
        assertThat(response.isFailure()).isTrue();
        TradingBot unchangedBot = tradingBotRepository.findByMarket(market).orElseThrow();
        assertThat(unchangedBot.getPosition().isNone()).isTrue();
        assertThat(orderApiHandler.getOrderHistory()).hasSize(1); // API 호출은 발생했지만
    }

    @Test
    @DisplayName("매도 주문이 성공하면 API 호출과 데이터베이스 업데이트가 원자적으로 실행된다")
    void shouldExecuteSellOrderAtomically() {
        // given
        String market = "KRW-BTC";
        TradingBot bot = TradingBot.createForMarket(market);
        TradingBot longBot = bot.executeBuyOrder(BigDecimal.valueOf(50000)); // 먼저 매수
        tradingBotRepository.saveOrUpdate(longBot);

        orderApiHandler.changeToSuccessMode();

        // when
        OrderResponse response = orderExecutionManager.executeSellOrderWithTransaction(
                longBot,
                BigDecimal.valueOf(55000),
                BigDecimal.valueOf(0.01)
        );

        // then
        assertThat(response.isSuccess()).isTrue();
        TradingBot updatedBot = tradingBotRepository.findByMarket(market).orElseThrow();
        assertThat(updatedBot.getPosition().isNone()).isTrue();
        assertThat(updatedBot.getLastOrderPrice()).isEqualTo(BigDecimal.valueOf(55000));
        assertThat(orderApiHandler.getOrderHistory()).hasSize(1);
    }

    @Test
    @DisplayName("매도 주문이 실패하면 데이터베이스 상태를 변경하지 않는다")
    void shouldKeepStateWhenSellOrderFails() {
        // given
        String market = "KRW-BTC";
        TradingBot bot = TradingBot.createForMarket(market);
        TradingBot longBot = bot.executeBuyOrder(BigDecimal.valueOf(50000)); // 먼저 매수
        tradingBotRepository.saveOrUpdate(longBot);

        orderApiHandler.changeToFailureMode();

        // when
        OrderResponse response = orderExecutionManager.executeSellOrderWithTransaction(
                longBot,
                BigDecimal.valueOf(55000),
                BigDecimal.valueOf(0.01)
        );

        // then - API 실패로 인해 봇 상태가 변경되지 않음
        assertThat(response.isFailure()).isTrue();
        TradingBot unchangedBot = tradingBotRepository.findByMarket(market).orElseThrow();
        assertThat(unchangedBot.getPosition().isLong()).isTrue(); // 여전히 LONG 상태
        assertThat(unchangedBot.getLastOrderPrice()).isEqualTo(BigDecimal.valueOf(50000)); // 기존 가격 유지
        assertThat(orderApiHandler.getOrderHistory()).hasSize(1); // API 호출은 발생했지만
    }

    @AfterEach
    void tearDown() {
        tradingBotRepository.clear();
        orderApiHandler.clear();
    }
}