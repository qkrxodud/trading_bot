package com.tradingbot.infrastructure.notification;

import com.tradingbot.domain.service.NotificationService;
import com.tradingbot.infrastructure.config.TelegramProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

@Service
@Slf4j
@RequiredArgsConstructor
public class TelegramNotificationService implements NotificationService {

    private final WebClient webClient = WebClient.create("https://api.telegram.org");
    private final TelegramProperties telegramProperties;
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public Mono<Void> notifyGoldenCross(final String market, final String timeframe) {
        if (!telegramProperties.isEnabled()) {
            return Mono.empty();
        }

        final String message = String.format(
            "🔥 **골든크로스 발생!** 🔥\n\n" +
            "📈 종목: %s\n" +
            "⏰ 시간: %s\n" +
            "📊 차트: %s\n" +
            "💰 매수 신호가 감지되었습니다!\n\n" +
            "#골든크로스 #매수신호 #트레이딩봇",
            market,
            LocalDateTime.now().format(formatter),
            timeframe
        );

        return sendMessage(message)
            .doOnSuccess(unused -> log.info("Golden cross notification sent for market: {}", market))
            .doOnError(error -> log.error("Failed to send golden cross notification for market: {}", market, error));
    }

    @Override
    public Mono<Void> notifyDeadCross(final String market, final String timeframe) {
        if (!telegramProperties.isEnabled()) {
            return Mono.empty();
        }

        final String message = String.format(
            "💀 **데드크로스 발생!** 💀\n\n" +
            "📉 종목: %s\n" +
            "⏰ 시간: %s\n" +
            "📊 차트: %s\n" +
            "🔻 매도 신호가 감지되었습니다!\n\n" +
            "#데드크로스 #매도신호 #트레이딩봇",
            market,
            LocalDateTime.now().format(formatter),
            timeframe
        );

        return sendMessage(message)
            .doOnSuccess(unused -> log.info("Dead cross notification sent for market: {}", market))
            .doOnError(error -> log.error("Failed to send dead cross notification for market: {}", market, error));
    }

    @Override
    public Mono<Void> notifyBuyOrder(final String market, final String price, final boolean success) {
        if (!telegramProperties.isEnabled()) {
            return Mono.empty();
        }

        final String emoji = success ? "✅" : "❌";
        final String status = success ? "성공" : "실패";

        final String message = String.format(
            "%s **매수 주문 %s** %s\n\n" +
            "📈 종목: %s\n" +
            "💰 가격: %s원\n" +
            "⏰ 시간: %s\n\n" +
            "#매수주문 #트레이딩봇",
            emoji, status, emoji,
            market,
            price,
            LocalDateTime.now().format(formatter)
        );

        return sendMessage(message)
            .doOnSuccess(unused -> log.info("Buy order notification sent for market: {} - Success: {}", market, success))
            .doOnError(error -> log.error("Failed to send buy order notification for market: {}", market, error));
    }

    @Override
    public Mono<Void> notifySellOrder(final String market, final String price, final boolean success) {
        if (!telegramProperties.isEnabled()) {
            return Mono.empty();
        }

        final String emoji = success ? "✅" : "❌";
        final String status = success ? "성공" : "실패";

        final String message = String.format(
            "%s **매도 주문 %s** %s\n\n" +
            "📉 종목: %s\n" +
            "💰 가격: %s원\n" +
            "⏰ 시간: %s\n\n" +
            "#매도주문 #트레이딩봇",
            emoji, status, emoji,
            market,
            price,
            LocalDateTime.now().format(formatter)
        );

        return sendMessage(message)
            .doOnSuccess(unused -> log.info("Sell order notification sent for market: {} - Success: {}", market, success))
            .doOnError(error -> log.error("Failed to send sell order notification for market: {}", market, error));
    }

    private Mono<Void> sendMessage(final String message) {
        final String url = String.format("/bot%s/sendMessage", telegramProperties.getBotToken());

        final Map<String, Object> requestBody = Map.of(
            "chat_id", telegramProperties.getChatId(),
            "text", message,
            "parse_mode", "Markdown"
        );

        return webClient.post()
            .uri(url)
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(requestBody)
            .retrieve()
            .bodyToMono(String.class)
            .then()
            .onErrorResume(error -> {
                log.error("Failed to send telegram message", error);
                return Mono.empty();
            });
    }
}