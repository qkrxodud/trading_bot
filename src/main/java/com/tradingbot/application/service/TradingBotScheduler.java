package com.tradingbot.application.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class TradingBotScheduler {

    private final TradingService tradingService;
    private static final String BTC_MARKET = "KRW-BTC";
    private static final String ETH_MARKET = "KRW-ETH";
    private static final String XRP_MARKET = "KRW-XRP";
    private static final String WAL_MARKET = "KRW-WAL";
    private static final String ZBT_MARKET = "KRW-ZBT";

    // 1초마다 거래 전략을 실행합니다
    @Scheduled(fixedDelay = 60000)
    public void executeTradingStrategy() {
        log.debug("Starting trading strategy execution for market: {}", BTC_MARKET);

        tradingService.processTradingSignal(BTC_MARKET)
                .doOnError(error -> log.error("Error executing trading strategy for market: {}", BTC_MARKET, error))
                .subscribe();
    }

    @Scheduled(fixedDelay = 60000)
    public void executeTradingStrategy2() {
        log.debug("Starting trading strategy execution for market: {}", ETH_MARKET);

        tradingService.processTradingSignal(ETH_MARKET)
                .doOnError(error -> log.error("Error executing trading strategy for market: {}", ETH_MARKET, error))
                .subscribe();
    }

    @Scheduled(fixedDelay = 60000)
    public void executeTradingStrategy3() {
        log.debug("Starting trading strategy execution for market: {}", XRP_MARKET);

        tradingService.processTradingSignal(XRP_MARKET)
                .doOnError(error -> log.error("Error executing trading strategy for market: {}", XRP_MARKET, error))
                .subscribe();
    }

    @Scheduled(fixedDelay = 60000)
    public void executeTradingStrategy4() {
        log.debug("Starting trading strategy execution for market: {}", WAL_MARKET);

        tradingService.processTradingSignal(WAL_MARKET)
                .doOnError(error -> log.error("Error executing trading strategy for market: {}", WAL_MARKET, error))
                .subscribe();
    }

    @Scheduled(fixedDelay = 60000)
    public void executeTradingStrategy5() {
        log.debug("Starting trading strategy execution for market: {}", ZBT_MARKET);

        tradingService.processTradingSignal(ZBT_MARKET)
                .doOnError(error -> log.error("Error executing trading strategy for market: {}", ZBT_MARKET, error))
                .subscribe();
    }
}