package com.tradingbot.domain.service;

import reactor.core.publisher.Mono;

public interface NotificationService {

    /**
     * 골든크로스 발생 시 알림을 전송한다
     */
    Mono<Void> notifyGoldenCross(String market, String timeframe);

    /**
     * 데드크로스 발생 시 알림을 전송한다
     */
    Mono<Void> notifyDeadCross(String market, String timeframe);

    /**
     * 매수 주문 실행 알림을 전송한다
     */
    Mono<Void> notifyBuyOrder(String market, String price, boolean success);

    /**
     * 매도 주문 실행 알림을 전송한다
     */
    Mono<Void> notifySellOrder(String market, String price, boolean success);
}