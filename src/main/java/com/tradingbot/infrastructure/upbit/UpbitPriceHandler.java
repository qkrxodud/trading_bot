package com.tradingbot.infrastructure.upbit;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tradingbot.domain.model.Price;
import com.tradingbot.infrastructure.config.TradingBotConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class UpbitPriceHandler {

    private final TradingBotConfig config;
    private final WebClient webClient = WebClient.builder()
            .codecs(configurer -> configurer.defaultCodecs().maxInMemorySize(1024 * 1024))
            .build();
    private final ObjectMapper objectMapper = new ObjectMapper();

    public Mono<List<Price>> getCandles(String market, int count) {
        return webClient.get()
                .uri(uriBuilder -> uriBuilder
                        .scheme("https")
                        .host("api.upbit.com")
                        .path("/v1/candles/minutes/1")
                        .queryParam("market", market)
                        .queryParam("count", count)
                        .build())
                .retrieve()
                .bodyToMono(String.class)
                .map(this::parseCandles)
                .doOnError(error -> log.error("Failed to fetch candles for market: {}", market, error))
                .onErrorReturn(List.of());
    }

    private List<Price> parseCandles(String response) {
        try {
            JsonNode jsonNode = objectMapper.readTree(response);
            return jsonNode.isArray() ?
                    parseCandles(jsonNode) :
                    List.of();
        } catch (Exception e) {
            log.error("Failed to parse candles response", e);
            return List.of();
        }
    }

    private List<Price> parseCandles(JsonNode candlesArray) {
        List<Price> prices = new ArrayList<>();

        for (JsonNode candle : candlesArray) {
            try {
                String market = candle.get("market").asText();
                BigDecimal tradePrice = new BigDecimal(candle.get("trade_price").asText());
                String candleDateTimeUtc = candle.get("candle_date_time_utc").asText();

                LocalDateTime timestamp = LocalDateTime.parse(candleDateTimeUtc.replace("T", "T").substring(0, 19));

                Price price = Price.of(market, tradePrice, timestamp);
                prices.add(price);
            } catch (Exception e) {
                log.warn("Failed to parse candle data", e);
            }
        }

        return prices.stream()
                .sorted(Comparator.comparing(Price::getTimestamp))
                .toList();
    }
}