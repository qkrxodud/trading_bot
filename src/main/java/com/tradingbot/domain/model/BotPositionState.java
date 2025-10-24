package com.tradingbot.domain.model;

public enum BotPositionState {
    NONE,
    LONG;

    public boolean canBuy() {
        return this == NONE;
    }

    public boolean canSell() {
        return this == LONG;
    }

    public boolean isNone() {
        return this == NONE;
    }

    public boolean isLong() {
        return this == LONG;
    }
}