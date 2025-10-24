package com.tradingbot.domain.event;

import lombok.Getter;

@Getter
public class GoldenCrossEvent extends TradingSignalEvent {

    public static GoldenCrossEvent of(String market, String timeframe) {
        return new GoldenCrossEvent(market, timeframe);
    }

    private GoldenCrossEvent(String market, String timeframe) {
        super(market, timeframe);
    }
}