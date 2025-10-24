package com.tradingbot.domain.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@RequiredArgsConstructor
public class MovingAverageSignal {
    private final SignalType type;
    private final String market;
    private final BigDecimal shortMA;
    private final BigDecimal longMA;
    private final BigDecimal currentPrice;
    private final LocalDateTime timestamp;

    public enum SignalType {
        GOLDEN_CROSS,
        DEAD_CROSS,
        NO_SIGNAL;

        public boolean isBuySignal() {
            return this == GOLDEN_CROSS;
        }

        public boolean isSellSignal() {
            return this == DEAD_CROSS;
        }

        public boolean isNoSignal() {
            return this == NO_SIGNAL;
        }

        public boolean isTradableSignal() {
            return this == GOLDEN_CROSS || this == DEAD_CROSS;
        }

        public boolean isNotTradableSignal() {
            return this == NO_SIGNAL;
        }
    }

    // 골든크로스 신호를 생성합니다 (단기이평 > 장기이평으로 돌파)
    public static MovingAverageSignal goldenCross(String market, BigDecimal shortMA, BigDecimal longMA, BigDecimal currentPrice, LocalDateTime timestamp) {
        return new MovingAverageSignal(SignalType.GOLDEN_CROSS, market, shortMA, longMA, currentPrice, timestamp);
    }

    // 데드크로스 신호를 생성합니다 (단기이평 < 장기이평으로 돌파)
    public static MovingAverageSignal deadCross(String market, BigDecimal shortMA, BigDecimal longMA, BigDecimal currentPrice, LocalDateTime timestamp) {
        return new MovingAverageSignal(SignalType.DEAD_CROSS, market, shortMA, longMA, currentPrice, timestamp);
    }

    // 크로스 없는 일반 신호를 생성합니다
    public static MovingAverageSignal noSignal(String market, BigDecimal shortMA, BigDecimal longMA, BigDecimal currentPrice, LocalDateTime timestamp) {
        return new MovingAverageSignal(SignalType.NO_SIGNAL, market, shortMA, longMA, currentPrice, timestamp);
    }

    public boolean isBuySignal() {
        return type.isBuySignal();
    }

    public boolean isSellSignal() {
        return type.isSellSignal();
    }

    public boolean isNoSignal() {
        return type.isNoSignal();
    }

    // 실제 거래 가능한 신호인지 확인합니다
    public boolean isTradableSignal() {
        return type.isTradableSignal();
    }

    // 거래 불가능한 신호인지 확인합니다
    public boolean isNotTradableSignal() {
        return !type.isTradableSignal();
    }
}