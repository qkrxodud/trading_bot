package com.tradingbot.fake;

import com.tradingbot.domain.model.TradingBot;
import com.tradingbot.domain.repository.TradingBotRepository;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class FakeTradingBotRepository implements TradingBotRepository {

    private final Map<Long, TradingBot> store = new HashMap<>();
    private final Map<String, TradingBot> marketIndex = new HashMap<>();
    private Long sequence = 1L;

    @Override
    public TradingBot saveOrUpdate(TradingBot tradingBot) {
        if (tradingBot.getId() == null) {
            setId(tradingBot, sequence++);
        }

        store.put(tradingBot.getId(), tradingBot);
        marketIndex.put(tradingBot.getMarket(), tradingBot);
        return tradingBot;
    }

    @Override
    public Optional<TradingBot> findById(Long id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public Optional<TradingBot> findByMarket(String market) {
        return Optional.ofNullable(marketIndex.get(market));
    }

    @Override
    public void deleteAll() {
        store.clear();
        marketIndex.clear();
        sequence = 1L;
    }

    public int count() {
        return store.size();
    }

    public void clear() {
        deleteAll();
    }

    private void setId(TradingBot bot, Long id) {
        try {
            var idField = TradingBot.class.getDeclaredField("id");
            idField.setAccessible(true);
            idField.set(bot, id);
        } catch (Exception e) {
            throw new RuntimeException("Failed to set ID", e);
        }
    }
}