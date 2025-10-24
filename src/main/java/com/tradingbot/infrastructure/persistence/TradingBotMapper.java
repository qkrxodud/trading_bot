package com.tradingbot.infrastructure.persistence;

import com.tradingbot.domain.model.TradingBot;
import org.springframework.stereotype.Component;

/**
 * 도메인 모델과 JPA 엔티티 간 변환을 담당하는 매퍼
 */
@Component
public class TradingBotMapper {

    /**
     * 도메인 모델을 JPA 엔티티로 변환
     * @param domain 도메인 모델
     * @return JPA 엔티티
     */
    public TradingBotJpaEntity toEntity(TradingBot domain) {
        return TradingBotJpaEntity.from(
                domain.getMarket(),
                domain.getPosition(),
                domain.getLastOrderPrice(),
                domain.getCreatedAt(),
                domain.getUpdatedAt()
        );
    }

    /**
     * JPA 엔티티를 도메인 모델로 변환
     * @param entity JPA 엔티티
     * @return 도메인 모델
     */
    public TradingBot toDomain(TradingBotJpaEntity entity) {
        return TradingBot.from(
                entity.getId(),
                entity.getMarket(),
                entity.getPosition(),
                entity.getLastOrderPrice(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }

    /**
     * 도메인 모델의 변경사항을 기존 JPA 엔티티에 반영
     * @param entity 업데이트할 JPA 엔티티
     * @param domain 변경된 도메인 모델
     */
    public void updateEntity(TradingBotJpaEntity entity, TradingBot domain) {
        entity.updateFromDomain(
                domain.getMarket(),
                domain.getPosition(),
                domain.getLastOrderPrice(),
                domain.getUpdatedAt()
        );
    }
}