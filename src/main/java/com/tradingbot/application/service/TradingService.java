package com.tradingbot.application.service;

import com.tradingbot.application.dto.OrderResponse;
import com.tradingbot.domain.event.DeadCrossEvent;
import com.tradingbot.domain.event.GoldenCrossEvent;
import com.tradingbot.domain.event.OrderExecutionEvent;
import com.tradingbot.domain.model.*;
import com.tradingbot.domain.service.TechnicalIndicator;
import com.tradingbot.infrastructure.config.TradingBotConfig;
import com.tradingbot.infrastructure.upbit.UpbitPriceHandler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
@Slf4j
public class TradingService {

    private final TradingBotExecutionManager orderExecutionManager;
    private final UpbitPriceHandler priceHandler;
    private final TechnicalIndicator<MovingAverageSignal> technicalIndicator;
    private final TradingBotConfig config;
    private final ApplicationEventPublisher eventPublisher;

    public Mono<Void> processTradingSignal(String market) {
        return priceHandler.getCandles(market, config.getLongPeriod() + 5)
                .flatMap(prices -> processMarketPrices(market, prices));
    }

    private Mono<Void> executeTradeBySignal(String market, MovingAverageSignal signal) {
        return Mono.fromCallable(() -> {
                    TradingBot bot = orderExecutionManager.findOrCreateBot(market);
                    bot.initTradeDecision(signal);
                    return bot;
                })
                .subscribeOn(Schedulers.boundedElastic())
                .flatMap(this::executeTradeDecision);
    }


    private Mono<Void> executeTradeDecision(TradingBot tradingBot) {
        if (tradingBot.isDecisionTypeBuy()) {
            return executeBuyOrder(tradingBot);
        }
        if (tradingBot.isDecisionTypeSell()) {
            return executeSellOrder(tradingBot);
        }
        return Mono.empty();
    }

    private Mono<Void> executeBuyOrder(TradingBot bot) {
        return Mono.fromCallable(() -> orderExecutionManager.executeBuyOrderWithTransaction(
                        bot,
                        bot.getCurrentPrice(),
                        config.getDefaultVolumeAsBigDecimal()
                )).subscribeOn(Schedulers.boundedElastic())
                .doOnNext(response -> {
                    if (response.isFailure()) {
                        log.warn("Buy order failed for market: {} - {}", bot.getMarket(), response.getErrorMessage());
                    } else {
                        log.info("Buy order succeeded for market: {} at price: {}", bot.getMarket(), bot.getCurrentPrice());
                    }
                })
                .doOnNext(response -> publishOrderExecutionEvent(bot, response, true))
                .then();
    }

    private Mono<Void> executeSellOrder(TradingBot bot) {
        return Mono.fromCallable(() -> orderExecutionManager.executeSellOrderWithTransaction(
                        bot,
                        bot.getCurrentPrice(),
                        config.getDefaultVolumeAsBigDecimal()
                )).subscribeOn(Schedulers.boundedElastic())
                .doOnNext(response -> {
                    if (response.isFailure()) {
                        log.warn("Sell order failed for market: {} - {}", bot.getMarket(), response.getErrorMessage());
                    } else {
                        log.info("Sell order succeeded for market: {} at price: {}", bot.getMarket(), bot.getCurrentPrice());
                    }
                })
                .doOnNext(response -> publishOrderExecutionEvent(bot, response, false))
                .then();
    }

    // 시장 가격 데이터를 처리하여 거래 신호를 생성합니다
    private Mono<Void> processMarketPrices(String market, List<Price> prices) {
        if (isInsufficientPriceData(prices)) {
            log.warn("Not enough price data for market: {}", market);
            return Mono.empty();
        }

        MovingAverageSignal signal = calculateMovingAverageSignal(prices);
        logSignalCalculation(market, signal);

        if (isNotTradableSignal(signal)) {
            logNoTradableSignal(market, signal);
            return Mono.empty();
        }

        publishSignalEvent(market, signal);
        return executeTradeBySignal(market, signal);
    }

    // 가격 데이터가 충분한지 확인합니다
    private boolean isInsufficientPriceData(List<Price> prices) {
        return prices.size() < config.getLongPeriod();
    }

    // 이동평균 신호를 계산합니다
    private MovingAverageSignal calculateMovingAverageSignal(List<Price> prices) {
        return technicalIndicator.calculate(
                prices,
                config.getShortPeriod(),
                config.getLongPeriod()
        );
    }

    private void logSignalCalculation(String market, MovingAverageSignal signal) {
        if (Objects.nonNull(signal)) {
            log.info("Moving average calculated for market: {} - Signal: {}, MA5: {}, MA20: {}",
                    market, signal.getType(), signal.getShortMA(), signal.getLongMA());
        }
    }

    private boolean isNotTradableSignal(MovingAverageSignal signal) {
        return Objects.isNull(signal) || signal.isNotTradableSignal();
    }

    private void logNoTradableSignal(String market, MovingAverageSignal signal) {
        if (Objects.nonNull(signal)) {
            log.debug("No tradable signal for market: {} - Signal: {}, MA5: {}, MA20: {}",
                    market, signal.getType(), signal.getShortMA(), signal.getLongMA());
            return;
        }

        log.debug("Signal calculation returned null for market: {}", market);
    }

    // 거래 신호 이벤트를 발행합니다
    private void publishSignalEvent(String market, MovingAverageSignal signal) {
        if (Objects.isNull(signal)) {
            return;
        }

        if (signal.getType() == MovingAverageSignal.SignalType.GOLDEN_CROSS) {
            eventPublisher.publishEvent(GoldenCrossEvent.of(market, "5분/20분 이동평균"));
            log.debug("Published GoldenCross event for market: {}", market);
        }

        if (signal.getType() == MovingAverageSignal.SignalType.DEAD_CROSS) {
            eventPublisher.publishEvent(DeadCrossEvent.of(market, "5분/20분 이동평균"));
            log.debug("Published DeadCross event for market: {}", market);
        }
    }

    // 주문 실행 이벤트를 발행합니다
    private void publishOrderExecutionEvent(TradingBot bot, OrderResponse response, boolean isBuyOrder) {
        final String priceString = bot.getCurrentPrice().toPlainString();

        if (isBuyOrder) {
            eventPublisher.publishEvent(OrderExecutionEvent.buyOrder(bot.getMarket(), priceString, response.isSuccess()));
            log.debug("Published buy order execution event for market: {} - Success: {}", bot.getMarket(), response.isSuccess());
        } else {
            eventPublisher.publishEvent(OrderExecutionEvent.sellOrder(bot.getMarket(), priceString, response.isSuccess()));
            log.debug("Published sell order execution event for market: {} - Success: {}", bot.getMarket(), response.isSuccess());
        }
    }
}