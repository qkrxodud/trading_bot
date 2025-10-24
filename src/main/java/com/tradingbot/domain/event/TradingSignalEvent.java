package com.tradingbot.domain.event;

import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public abstract class TradingSignalEvent {
    protected final String market;
    protected final String timeframe;
    protected final LocalDateTime timestamp;

    protected TradingSignalEvent(String market, String timeframe) {
        this.market = market;
        this.timeframe = timeframe;
        this.timestamp = LocalDateTime.now();
    }
}