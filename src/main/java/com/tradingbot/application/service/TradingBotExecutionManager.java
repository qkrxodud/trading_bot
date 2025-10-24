package com.tradingbot.application.service;

import com.tradingbot.application.dto.OrderResponse;
import com.tradingbot.domain.model.TradingBot;
import com.tradingbot.domain.repository.TradingBotRepository;
import com.tradingbot.domain.service.OrderApiHandler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/**
 * 주문 실행 매니저
 * 트랜잭션 관리와 봇 생명주기를 담당하는 애플리케이션 매니저
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class TradingBotExecutionManager {

    private final TradingBotRepository tradingBotRepository;
    private final OrderApiHandler orderApiHandler;

    /**
     * 시장에 해당하는 트레이딩 봇을 조회하거나 새로 생성합니다
     * 트랜잭션 적용: 새 봇 생성 시에만
     */
    @Transactional
    public TradingBot findOrCreateBot(String market) {
        return tradingBotRepository.findByMarket(market)
                .orElseGet(() -> {
                    TradingBot savedBot = tradingBotRepository.saveOrUpdate(TradingBot.createForMarket(market));
                    log.debug("Created new trading bot for market: {}", market);
                    return savedBot;
                });
    }

    /**
     * 매수 주문을 실행합니다 (올바른 트랜잭션 롤백 처리)
     * 예외를 다시 던져서 트랜잭션 롤백을 보장
     */
    @Transactional(timeout = 30, rollbackFor = Exception.class)
    public OrderResponse executeBuyOrderWithTransaction(TradingBot bot, BigDecimal price, BigDecimal volume) {
        // 사전 검증: 매수 가능 여부 확인
        if (!bot.canBuy()) {
            log.warn("Buy order skipped for market: {} - Invalid position state: current position is {}",
                    bot.getMarket(), bot.getPosition());
            return OrderResponse.failure("Cannot buy: current position is " + bot.getPosition());
        }

        // 단일 트랜잭션 내에서 API 호출 + DB 업데이트
        TradingBot.OrderExecutionResult result = bot.executeBuyOrderWithApi(orderApiHandler, price, volume);

        // API 성공 시에만 DB 저장 (같은 트랜잭션)
        if (result.getResponse().isSuccess()) {
            tradingBotRepository.saveOrUpdate(result.getUpdatedBot());
            log.info("Buy order and DB update completed successfully for market: {} at price: {}",
                    bot.getMarket(), price);
        } else {
            log.warn("Buy order failed for market: {} - {}",
                    bot.getMarket(), result.getResponse().getErrorMessage());
        }

        return result.getResponse();

        // try-catch 제거 → 예외 발생 시 자동으로 메서드 밖으로 던져져서 롤백됨
    }

    /**
     * 매수 주문을 실행합니다 (예외 처리 포함 버전)
     * 호출하는 쪽에서 예외 대신 실패 응답을 받고 싶은 경우
     */
    public OrderResponse executeBuyOrderSafely(TradingBot bot, BigDecimal price, BigDecimal volume) {
        try {
            return executeBuyOrderWithTransaction(bot, price, volume);
        } catch (Exception e) {
            // 여기서 예외를 catch → 트랜잭션은 이미 롤백됨
            log.error("Buy order transaction failed for market: {} - Transaction rolled back",
                    bot.getMarket(), e);
            return OrderResponse.failure("Order execution failed: " + e.getMessage());
        }
    }


    /**
     * 매도 주문을 실행합니다 (올바른 트랜잭션 롤백 처리)
     * 예외를 다시 던져서 트랜잭션 롤백을 보장
     */
    @Transactional(timeout = 30, rollbackFor = Exception.class)
    public OrderResponse executeSellOrderWithTransaction(TradingBot bot, BigDecimal price, BigDecimal volume) {
        // 사전 검증: 매도 가능 여부 확인
        if (!bot.canSell()) {
            log.warn("Sell order skipped for market: {} - Invalid position state: current position is {}",
                    bot.getMarket(), bot.getPosition());
            return OrderResponse.failure("Cannot sell: current position is " + bot.getPosition());
        }

        // 단일 트랜잭션 내에서 API 호출 + DB 업데이트
        TradingBot.OrderExecutionResult result = bot.executeSellOrderWithApi(orderApiHandler, price, volume);

        // API 성공 시에만 DB 저장 (같은 트랜잭션)
        if (result.getResponse().isSuccess()) {
            tradingBotRepository.saveOrUpdate(result.getUpdatedBot());
            log.info("Sell order and DB update completed successfully for market: {} at price: {}",
                    bot.getMarket(), price);
        } else {
            log.warn("Sell order failed for market: {} - {}",
                    bot.getMarket(), result.getResponse().getErrorMessage());
        }

        return result.getResponse();

        // try-catch 제거 → 예외 발생 시 자동으로 메서드 밖으로 던져져서 롤백됨
    }

    /**
     * 매도 주문을 실행합니다 (예외 처리 포함 버전)
     * 호출하는 쪽에서 예외 대신 실패 응답을 받고 싶은 경우
     */
    public OrderResponse executeSellOrderSafely(TradingBot bot, BigDecimal price, BigDecimal volume) {
        try {
            return executeSellOrderWithTransaction(bot, price, volume);
        } catch (Exception e) {
            // 여기서 예외를 catch → 트랜잭션은 이미 롤백됨
            log.error("Sell order transaction failed for market: {} - Transaction rolled back",
                    bot.getMarket(), e);
            return OrderResponse.failure("Order execution failed: " + e.getMessage());
        }
    }
}