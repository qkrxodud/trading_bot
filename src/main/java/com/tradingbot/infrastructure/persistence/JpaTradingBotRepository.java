package com.tradingbot.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface JpaTradingBotRepository extends JpaRepository<TradingBotJpaEntity, Long> {
    Optional<TradingBotJpaEntity> findByMarket(String market);
}