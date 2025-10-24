package com.tradingbot.infrastructure.persistence;

import com.tradingbot.domain.model.TradingBot;
import com.tradingbot.domain.repository.TradingBotRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * TradingBot 도메인 리포지토리의 JPA 구현체
 * 도메인 모델과 JPA 엔티티 간 변환을 담당
 */
@Repository
@RequiredArgsConstructor
public class TradingBotRepositoryImpl implements TradingBotRepository {

    private final JpaTradingBotRepository jpaRepository;
    private final TradingBotMapper mapper;

    @Override
    public TradingBot saveOrUpdate(TradingBot tradingBot) {
        if (tradingBot.getId() == null) {
            // 새로운 엔티티 생성
            TradingBotJpaEntity entity = mapper.toEntity(tradingBot);
            TradingBotJpaEntity savedEntity = jpaRepository.save(entity);
            return mapper.toDomain(savedEntity);
        }
        // 기존 엔티티 업데이트
        TradingBotJpaEntity existingEntity = jpaRepository.findById(tradingBot.getId())
                .orElseThrow(() -> new IllegalArgumentException("TradingBot not found with id: " + tradingBot.getId()));
        mapper.updateEntity(existingEntity, tradingBot);
        TradingBotJpaEntity savedEntity = jpaRepository.save(existingEntity);
        return mapper.toDomain(savedEntity);
    }

    @Override
    public Optional<TradingBot> findById(Long id) {
        return jpaRepository.findById(id)
                .map(mapper::toDomain);
    }

    @Override
    public Optional<TradingBot> findByMarket(String market) {
        return jpaRepository.findByMarket(market)
                .map(mapper::toDomain);
    }

    @Override
    public void deleteAll() {
        jpaRepository.deleteAll();
    }
}