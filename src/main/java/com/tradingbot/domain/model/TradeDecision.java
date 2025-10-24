package com.tradingbot.domain.model;

import lombok.Getter;

@Getter
public class TradeDecision {
    private final MovingAverageSignal signal;
    private final Type type;

    private TradeDecision(MovingAverageSignal signal, Type type) {
        this.signal = signal;
        this.type = type;
    }

    public static TradeDecision buy(MovingAverageSignal signal) {
        return new TradeDecision(signal, Type.BUY);
    }

    public static TradeDecision sell(MovingAverageSignal signal) {
        return new TradeDecision(signal, Type.SELL);
    }

    public static TradeDecision noTrade(MovingAverageSignal signal) {
        return new TradeDecision(signal, Type.NO_TRADE);
    }

    public enum Type {
        BUY, SELL, NO_TRADE
    }
}
