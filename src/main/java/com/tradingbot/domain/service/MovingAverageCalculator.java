package com.tradingbot.domain.service;

import com.tradingbot.domain.model.MovingAverageSignal;
import com.tradingbot.domain.model.Price;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

@Component
public class MovingAverageCalculator implements TechnicalIndicator<MovingAverageSignal> {

    private static final MathContext MATH_CONTEXT = new MathContext(20, RoundingMode.HALF_UP);

    @Override
    public MovingAverageSignal calculate(List<Price> prices, int shortPeriod, int longPeriod) {
        return calculateSignal(prices, shortPeriod, longPeriod);
    }

    @Override
    public int getMinimumDataSize(int longPeriod) {
        return longPeriod + 1; // 크로스 분석을 위해 +1
    }

    @Override
    public String getIndicatorName() {
        return "Moving Average Cross";
    }

    public MovingAverageSignal calculateSignal(List<Price> prices, int shortPeriod, int longPeriod) {
        validateInputs(prices, shortPeriod, longPeriod);

        //방어적 복사
        List<Price> safePrices = new ArrayList<>(prices);

        // 정확한 시계열 분석을 위해 타임스탬프 순으로 정렬합니다
        safePrices.sort(Comparator.comparing(Price::getTimestamp));

        if (isInsufficientData(safePrices, longPeriod)) {
            Price latestPrice = getLatestPrice(safePrices);
            return MovingAverageSignal.noSignal(
                    latestPrice.getMarket(),
                    null,
                    null,
                    latestPrice.getValue(),
                    latestPrice.getTimestamp()
            );
        }

        Price latestPrice = getLatestPrice(safePrices);
        BigDecimal shortMA = calculateMovingAverage(safePrices, shortPeriod);
        BigDecimal longMA = calculateMovingAverage(safePrices, longPeriod);

        if (isInsufficientDataForCross(safePrices, longPeriod)) {
            return createNoSignal(latestPrice, shortMA, longMA);
        }

        return detectCrossoverSignal(safePrices, shortPeriod, longPeriod, latestPrice, shortMA, longMA);
    }

    private void validateInputs(List<Price> prices, int shortPeriod, int longPeriod) {
        if (Objects.isNull(prices)) {
            throw new IllegalArgumentException("Price list cannot be null");
        }
        if (prices.isEmpty()) {
            throw new IllegalArgumentException("Price list cannot be empty");
        }
        if (shortPeriod <= 0) {
            throw new IllegalArgumentException("Short period must be greater than 0");
        }
        if (longPeriod <= 0) {
            throw new IllegalArgumentException("Long period must be greater than 0");
        }
        if (shortPeriod >= longPeriod) {
            throw new IllegalArgumentException("Short period must be less than long period for crossover analysis");
        }

        // null 요소 및 음수 가격 검사
        for (int i = 0; i < prices.size(); i++) {
            if (Objects.isNull(prices.get(i))) {
                throw new IllegalArgumentException("Price list cannot contain null elements at index " + i);
            }
            if (prices.get(i).getValue().compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException("Price cannot be negative");
            }
        }
    }

    private boolean isInsufficientData(List<Price> prices, int longPeriod) {
        return prices.size() < longPeriod;
    }

    private boolean isInsufficientDataForCross(List<Price> prices, int longPeriod) {
        return prices.size() < longPeriod + 1;
    }

    // 최신 가격을 가져옵니다
    private Price getLatestPrice(List<Price> prices) {
        if (prices.isEmpty()) {
            throw new IllegalArgumentException("Price list cannot be empty");
        }
        return prices.get(prices.size() - 1);
    }

    private MovingAverageSignal createNoSignal(Price latestPrice, BigDecimal shortMA, BigDecimal longMA) {
        return MovingAverageSignal.noSignal(
                latestPrice.getMarket(),
                shortMA,
                longMA,
                latestPrice.getValue(),
                latestPrice.getTimestamp()
        );
    }

    private MovingAverageSignal detectCrossoverSignal(List<Price> prices, int shortPeriod, int longPeriod,
                                                     Price latestPrice, BigDecimal shortMA, BigDecimal longMA) {
        // 이전 시점의 데이터로 이동평균 계산 (마지막 데이터 제외)
        List<Price> prevPrices = prices.subList(0, prices.size() - 1);

        // 이전 시점에서 충분한 데이터가 있는지 확인
        if (prevPrices.size() < longPeriod) {
            return createNoSignal(latestPrice, shortMA, longMA);
        }

        BigDecimal prevShortMA = calculateMovingAverage(prevPrices, shortPeriod);
        BigDecimal prevLongMA = calculateMovingAverage(prevPrices, longPeriod);

        if (isGoldenCross(prevShortMA, prevLongMA, shortMA, longMA)) {
            return MovingAverageSignal.goldenCross(
                    latestPrice.getMarket(), shortMA, longMA, latestPrice.getValue(), latestPrice.getTimestamp()
            );
        }

        if (isDeadCross(prevShortMA, prevLongMA, shortMA, longMA)) {
            return MovingAverageSignal.deadCross(
                    latestPrice.getMarket(), shortMA, longMA, latestPrice.getValue(), latestPrice.getTimestamp()
            );
        }

        return createNoSignal(latestPrice, shortMA, longMA);
    }

    // 골든크로스인지 확인합니다 (이전: 단기MA <= 장기MA, 현재: 단기MA > 장기MA)
    private boolean isGoldenCross(BigDecimal prevShortMA, BigDecimal prevLongMA, BigDecimal shortMA, BigDecimal longMA) {
        return prevShortMA.compareTo(prevLongMA) <= 0 && shortMA.compareTo(longMA) > 0;
    }

    // 데드크로스인지 확인합니다 (이전: 단기MA >= 장기MA, 현재: 단기MA < 장기MA)
    private boolean isDeadCross(BigDecimal prevShortMA, BigDecimal prevLongMA, BigDecimal shortMA, BigDecimal longMA) {
        return prevShortMA.compareTo(prevLongMA) >= 0 && shortMA.compareTo(longMA) < 0;
    }

    // 지정된 기간의 이동평균을 계산합니다
    private BigDecimal calculateMovingAverage(List<Price> prices, int period) {
        if (prices.size() < period) {
            throw new IllegalArgumentException("Not enough data for moving average calculation");
        }

        // 최근 period 개의 가격 합계 계산
        BigDecimal sum = prices.subList(prices.size() - period, prices.size())
                .stream()
                .map(Price::getValue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return sum.divide(BigDecimal.valueOf(period), MATH_CONTEXT);
    }
}