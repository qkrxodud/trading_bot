package com.tradingbot.domain.event;

import lombok.Getter;

@Getter
public class DeadCrossEvent extends TradingSignalEvent {

    public static DeadCrossEvent of(String market, String timeframe) {
        return new DeadCrossEvent(market, timeframe);
    }

    private DeadCrossEvent(String market, String timeframe) {
        super(market, timeframe);
    }
}