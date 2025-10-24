package com.tradingbot.infrastructure.config;

import lombok.Getter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;

/**
 * 트레이딩 봇 설정 정보
 * @Value 어노테이션을 통해 application.yml의 값을 직접 주입받습니다
 */
@Configuration
@Getter
public class TradingBotConfig {

    // Upbit 설정
    @Value("${tradingbot.upbit.websocket-url}")
    private String upbitWebsocketUrl;

    @Value("${tradingbot.upbit.rest-api-url}")
    private String upbitRestApiUrl;

    // 이동평균 전략 설정
    @Value("${tradingbot.strategy.moving-average.short-period}")
    private int shortPeriod;

    @Value("${tradingbot.strategy.moving-average.long-period}")
    private int longPeriod;

    // 주문 설정
    @Value("${tradingbot.order.default-volume}")
    private double defaultVolume;

    @Value("${tradingbot.order.retry-count}")
    private int retryCount;

    /**
     * 기본 거래량을 BigDecimal로 반환합니다
     */
    public BigDecimal getDefaultVolumeAsBigDecimal() {
        return BigDecimal.valueOf(defaultVolume);
    }
}