package com.tradingbot.domain.model;

public enum OrderSide {
    BUY,
    SELL;

    public boolean isBuy() {
        return this == BUY;
    }

    public boolean isSell() {
        return this == SELL;
    }

    // MovingAverageSignal의 SignalType과 매칭되는지 확인합니다
    public boolean matchesSignal(MovingAverageSignal.SignalType signalType) {
        return (this == BUY && signalType.isBuySignal()) ||
               (this == SELL && signalType.isSellSignal());
    }
}