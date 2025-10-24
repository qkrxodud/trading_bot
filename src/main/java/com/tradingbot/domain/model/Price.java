package com.tradingbot.domain.model;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

@Getter
@Builder
public class Price {
    private final String market;
    private final BigDecimal value;
    private final LocalDateTime timestamp;

    @Builder
    private Price(String market, BigDecimal value, LocalDateTime timestamp) {
        this.market = market;
        this.value = value;
        this.timestamp = timestamp;
    }

    public static Price of(String market, BigDecimal value, LocalDateTime timestamp) {
        validateInputs(market, value, timestamp);
        return Price.builder()
                .market(market)
                .value(value)
                .timestamp(timestamp)
                .build();
    }

    public static Price of(String market, double value, LocalDateTime timestamp) {
        return of(market, BigDecimal.valueOf(value), timestamp);
    }

    private static void validateInputs(String market, BigDecimal value, LocalDateTime timestamp) {
        if (Objects.isNull(market) || market.trim().isEmpty()) {
            throw new IllegalArgumentException("Market cannot be null or empty");
        }
        if (Objects.isNull(value)) {
            throw new IllegalArgumentException("Price value cannot be null");
        }
        if (Objects.isNull(timestamp)) {
            throw new IllegalArgumentException("Timestamp cannot be null");
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Price price = (Price) o;
        return Objects.equals(value, price.value) &&
                Objects.equals(market, price.market) &&
                Objects.equals(timestamp, price.timestamp);
    }

    @Override
    public int hashCode() {
        return Objects.hash(market, value, timestamp);
    }
}