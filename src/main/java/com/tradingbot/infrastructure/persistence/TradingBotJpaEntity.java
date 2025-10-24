package com.tradingbot.infrastructure.persistence;

import com.tradingbot.domain.model.BotPositionState;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "trading_bots")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TradingBotJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String market;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BotPositionState position;

    @Column(name = "last_order_price", precision = 19, scale = 8)
    private BigDecimal lastOrderPrice;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Builder
    private TradingBotJpaEntity(Long id, String market, BotPositionState position,
                               BigDecimal lastOrderPrice, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.market = market;
        this.position = position;
        this.lastOrderPrice = lastOrderPrice;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static TradingBotJpaEntity from(String market, BotPositionState position,
                                         BigDecimal lastOrderPrice, LocalDateTime createdAt, LocalDateTime updatedAt) {
        return TradingBotJpaEntity.builder()
                .market(market)
                .position(position)
                .lastOrderPrice(lastOrderPrice)
                .createdAt(createdAt)
                .updatedAt(updatedAt)
                .build();
    }

    public void updateFromDomain(String market, BotPositionState position,
                                BigDecimal lastOrderPrice, LocalDateTime updatedAt) {
        this.market = market;
        this.position = position;
        this.lastOrderPrice = lastOrderPrice;
        this.updatedAt = updatedAt;
    }
}