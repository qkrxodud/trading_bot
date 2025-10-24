package com.tradingbot.application.listener;

import com.tradingbot.domain.event.DeadCrossEvent;
import com.tradingbot.domain.event.GoldenCrossEvent;
import com.tradingbot.domain.event.OrderExecutionEvent;
import com.tradingbot.domain.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
@Slf4j
public class TradingNotificationListener {

    private final NotificationService notificationService;

    @EventListener
    @Async("notificationExecutor")
    public void handleGoldenCrossEvent(GoldenCrossEvent event) {
        log.info("Processing GoldenCross notification for market: {}", event.getMarket());

        notificationService.notifyGoldenCross(event.getMarket(), event.getTimeframe())
                .doOnSuccess(unused -> log.info("GoldenCross notification sent successfully for market: {}", event.getMarket()))
                .doOnError(error -> log.error("Failed to send GoldenCross notification for market: {}", event.getMarket(), error))
                .onErrorResume(error -> {
                    log.warn("Notification error handled gracefully for market: {}", event.getMarket());
                    return Mono.empty();
                })
                .subscribe();
    }

    @EventListener
    @Async("notificationExecutor")
    public void handleDeadCrossEvent(DeadCrossEvent event) {
        log.info("Processing DeadCross notification for market: {}", event.getMarket());

        notificationService.notifyDeadCross(event.getMarket(), event.getTimeframe())
                .doOnSuccess(unused -> log.info("DeadCross notification sent successfully for market: {}", event.getMarket()))
                .doOnError(error -> log.error("Failed to send DeadCross notification for market: {}", event.getMarket(), error))
                .onErrorResume(error -> {
                    log.warn("Notification error handled gracefully for market: {}", event.getMarket());
                    return Mono.empty();
                })
                .subscribe();
    }

    @EventListener
    @Async("notificationExecutor")
    public void handleOrderExecutionEvent(OrderExecutionEvent event) {
        log.info("Processing order execution notification for market: {} - Success: {}",
                event.getMarket(), event.isSuccess());

        if (event.isBuyOrder()) {
            notificationService.notifyBuyOrder(event.getMarket(), event.getPrice(), event.isSuccess())
                    .doOnSuccess(unused -> log.info("Buy order notification sent successfully for market: {}", event.getMarket()))
                    .doOnError(error -> log.error("Failed to send buy order notification for market: {}", event.getMarket(), error))
                    .onErrorResume(error -> {
                        log.warn("Buy order notification error handled gracefully for market: {}", event.getMarket());
                        return Mono.empty();
                    })
                    .subscribe();
        } else {
            notificationService.notifySellOrder(event.getMarket(), event.getPrice(), event.isSuccess())
                    .doOnSuccess(unused -> log.info("Sell order notification sent successfully for market: {}", event.getMarket()))
                    .doOnError(error -> log.error("Failed to send sell order notification for market: {}", event.getMarket(), error))
                    .onErrorResume(error -> {
                        log.warn("Sell order notification error handled gracefully for market: {}", event.getMarket());
                        return Mono.empty();
                    })
                    .subscribe();
        }
    }
}