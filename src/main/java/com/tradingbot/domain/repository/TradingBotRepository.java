package com.tradingbot.domain.repository;

import com.tradingbot.domain.model.TradingBot;

import java.util.Optional;

public interface TradingBotRepository {
    TradingBot saveOrUpdate(TradingBot tradingBot);
    Optional<TradingBot> findById(Long id);
    Optional<TradingBot> findByMarket(String market);
    void deleteAll();
}