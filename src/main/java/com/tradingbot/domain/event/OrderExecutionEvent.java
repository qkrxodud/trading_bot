package com.tradingbot.domain.event;

import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class OrderExecutionEvent {
    private final String market;
    private final String price;
    private final boolean success;
    private final boolean isBuyOrder;
    private final LocalDateTime timestamp;

    public static OrderExecutionEvent buyOrder(String market, String price, boolean success) {
        return new OrderExecutionEvent(market, price, success, true);
    }

    public static OrderExecutionEvent sellOrder(String market, String price, boolean success) {
        return new OrderExecutionEvent(market, price, success, false);
    }

    private OrderExecutionEvent(String market, String price, boolean success, boolean isBuyOrder) {
        this.market = market;
        this.price = price;
        this.success = success;
        this.isBuyOrder = isBuyOrder;
        this.timestamp = LocalDateTime.now();
    }
}