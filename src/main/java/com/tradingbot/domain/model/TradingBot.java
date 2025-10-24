package com.tradingbot.domain.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.tradingbot.application.dto.OrderRequest;
import com.tradingbot.application.dto.OrderResponse;
import com.tradingbot.domain.exception.InvalidMarketException;
import com.tradingbot.domain.exception.InvalidPositionStateException;
import com.tradingbot.domain.service.OrderApiHandler;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * 트레이딩 봇 도메인 모델
 * 비즈니스 로직을 담당하며 JPA와 분리된 순수 도메인 객체
 */
@Getter
public class TradingBot {
    private final Long id;
    private final String market;
    private final BotPositionState position;
    private final BigDecimal lastOrderPrice;
    private final LocalDateTime createdAt;
    private final LocalDateTime updatedAt;
    private TradeDecision tradeDecision;

    @Builder(access = AccessLevel.PRIVATE)
    private TradingBot(Long id, String market, BotPositionState position,
                      BigDecimal lastOrderPrice, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.market = market;
        this.position = position;
        this.lastOrderPrice = lastOrderPrice;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static TradingBot createForMarket(String market) {
        if (Objects.isNull(market) || market.trim().isEmpty()) {
            throw new InvalidMarketException(market);
        }
        final LocalDateTime now = LocalDateTime.now();
        return TradingBot.builder()
                .market(market)
                .position(BotPositionState.NONE)
                .createdAt(now)
                .updatedAt(now)
                .build();
    }

    public static TradingBot from(Long id, String market, BotPositionState position,
                                BigDecimal lastOrderPrice, LocalDateTime createdAt, LocalDateTime updatedAt) {
        return TradingBot.builder()
                .id(id)
                .market(market)
                .position(position)
                .lastOrderPrice(lastOrderPrice)
                .createdAt(createdAt)
                .updatedAt(updatedAt)
                .build();
    }

    public TradingBot executeBuyOrder(BigDecimal price) {
        if (!canBuy()) {
            throw new InvalidPositionStateException(market, position, "buy");
        }
        return TradingBot.builder()
                .id(this.id)
                .market(this.market)
                .position(BotPositionState.LONG)
                .lastOrderPrice(price)
                .createdAt(this.createdAt)
                .updatedAt(LocalDateTime.now())
                .build();
    }

    public TradingBot executeBuyOrder(double price) {
        return executeBuyOrder(BigDecimal.valueOf(price));
    }

    public TradingBot executeSellOrder(BigDecimal price) {
        if (!canSell()) {
            throw new InvalidPositionStateException(market, position, "sell");
        }
        return TradingBot.builder()
                .id(this.id)
                .market(this.market)
                .position(BotPositionState.NONE)
                .lastOrderPrice(price)
                .createdAt(this.createdAt)
                .updatedAt(LocalDateTime.now())
                .build();
    }

    public TradingBot executeSellOrder(double price) {
        return executeSellOrder(BigDecimal.valueOf(price));
    }

    public boolean canBuy() {
        return position.canBuy();
    }

    public boolean canSell() {
        return position.canSell();
    }

    /**
     * 매수 주문을 실행하고 API 응답에 따라 상태를 업데이트합니다
     * @param orderApiHandler API 핸들러
     * @param price 주문 가격
     * @param volume 주문 수량
     * @return 주문 응답과 업데이트된 봇
     */
    public OrderExecutionResult executeBuyOrderWithApi(OrderApiHandler orderApiHandler, BigDecimal price, BigDecimal volume) {
        if (!canBuy()) {
            throw new InvalidPositionStateException(market, position, "buy");
        }
        OrderResponse response = orderApiHandler.placeOrder(OrderRequest.buyOrder(market, price, volume));

        if (response.isSuccess()) {
            TradingBot updatedBot = executeBuyOrder(price);
            return new OrderExecutionResult(response, updatedBot);
        }

        return new OrderExecutionResult(response, this);
    }

    /**
     * 매도 주문을 실행하고 API 응답에 따라 상태를 업데이트합니다
     * @param orderApiHandler API 핸들러
     * @param price 주문 가격
     * @param volume 주문 수량
     * @return 주문 응답과 업데이트된 봇
     */
    public OrderExecutionResult executeSellOrderWithApi(OrderApiHandler orderApiHandler, BigDecimal price, BigDecimal volume) {
        if (!canSell()) {
            throw new InvalidPositionStateException(market, position, "sell");
        }
        OrderResponse response = orderApiHandler.placeOrder(OrderRequest.sellOrder(market, price, volume));

        if (response.isSuccess()) {
            TradingBot updatedBot = executeSellOrder(price);
            return new OrderExecutionResult(response, updatedBot);
        }

        return new OrderExecutionResult(response, this);
    }

    /**
     * 이동평균 신호를 분석하여 거래 결정을 내립니다
     * @param signal 이동평균 신호
     */
    public void initTradeDecision(MovingAverageSignal signal) {
        if (signal.isBuySignal() && canBuy()) {
            this.tradeDecision = TradeDecision.buy(signal);
            return;
        }

        if (signal.isSellSignal() && canSell()) {
            this.tradeDecision = TradeDecision.sell(signal);
            return;
        }
        this.tradeDecision = TradeDecision.noTrade(signal);
    }

    @JsonIgnore
    public BigDecimal getTradeDecisionSignalCurrentPrice() {
        if (Objects.isNull(tradeDecision)) {
            throw new IllegalStateException("TradeDecision이 초기화되지 않았습니다.");
        }
        return tradeDecision.getSignal().getCurrentPrice();
    }

    @JsonIgnore
    public boolean isDecisionTypeBuy() {
        if (Objects.isNull(tradeDecision)) {
            return false;
        }
        return tradeDecision.getSignal().isBuySignal();
    }

    @JsonIgnore
    public boolean isDecisionTypeSell() {
        if (Objects.isNull(tradeDecision)) {
            return false;
        }
        return tradeDecision.getSignal().isSellSignal();
    }

    public String getMarket() {
        return market;
    }

    @JsonIgnore
    public BigDecimal getCurrentPrice() {
        if (Objects.isNull(tradeDecision)) {
            throw new IllegalStateException("TradeDecision이 초기화되지 않았습니다.");
        }
        return tradeDecision.getSignal().getCurrentPrice();
    }


    /**
     * 주문 실행 결과를 담는 클래스
     */
    @Getter
    public static class OrderExecutionResult {
        private final OrderResponse response;
        private final TradingBot updatedBot;

        public OrderExecutionResult(OrderResponse response, TradingBot updatedBot) {
            this.response = response;
            this.updatedBot = updatedBot;
        }
    }


}