package com.tradingbot.domain.service;

import com.tradingbot.domain.model.Price;

import java.math.BigDecimal;
import java.util.List;

/**
 * 기술적 지표 계산을 위한 기본 인터페이스
 * 모든 기술적 지표 계산기는 이 인터페이스를 구현해야 합니다
 */
public interface TechnicalIndicator<T> {

    /**
     * 기술적 지표를 계산합니다
     * @param prices 가격 데이터
     * @param shortPeriod 단기 기간
     * @param longPeriod 장기 기간
     * @return 계산된 지표 값
     */
    T calculate(List<Price> prices, int shortPeriod, int longPeriod);

    /**
     * 계산에 필요한 최소 데이터 개수를 반환합니다
     * @param longPeriod 장기 기간
     * @return 최소 필요 데이터 개수
     */
    int getMinimumDataSize(int longPeriod);

    /**
     * 지표의 이름을 반환합니다
     * @return 지표 이름
     */
    String getIndicatorName();
}