package com.tradingbot.presentation.controller;

import com.tradingbot.application.service.TradingService;
import com.tradingbot.domain.model.TradingBot;
import com.tradingbot.domain.repository.TradingBotRepository;
import com.tradingbot.presentation.dto.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/trading-bot")
@RequiredArgsConstructor
@Slf4j
public class TradingBotController {

    private final TradingService tradingService;
    private final TradingBotRepository tradingBotRepository;

    @PostMapping("/process/{market}")
    public ResponseEntity<ApiResponse<String>> processTradingSignal(@PathVariable String market) {
        log.info("Manual trading signal processing requested for market: {}", market);

        tradingService.processTradingSignal(market).block();
        log.info("Trading signal processing completed for market: {}", market);

        return ResponseEntity.ok(ApiResponse.success("Trading signal processed for market: " + market, market));
    }

    @GetMapping("/status/{market}")
    public ResponseEntity<ApiResponse<TradingBot>> getBotStatus(@PathVariable String market) {
        log.info("Bot status requested for market: {}", market);

        Optional<TradingBot> bot = tradingBotRepository.findByMarket(market);

        if (bot.isPresent()) {
            log.info("Bot found for market: {} with position: {}", market, bot.get().getPosition());
            return ResponseEntity.ok(ApiResponse.success("Trading bot found for market: " + market, bot.get()));
        }

        log.warn("Bot not found for market: {}", market);
        return ResponseEntity.status(404)
                .body(ApiResponse.notFound("Trading bot not found for market: " + market, null));
    }

    @PostMapping("/initialize/{market}")
    public ResponseEntity<ApiResponse<TradingBot>> initializeBot(@PathVariable String market) {
        log.info("Bot initialization requested for market: {}", market);

        Optional<TradingBot> existingBot = tradingBotRepository.findByMarket(market);

        if (existingBot.isPresent()) {
            log.info("Bot already exists for market: {} with position: {}", market, existingBot.get().getPosition());
            return ResponseEntity.ok(ApiResponse.alreadyExists("Trading bot already exists for market: " + market, existingBot.get()));
        }

        TradingBot newBot = tradingBotRepository.saveOrUpdate(TradingBot.createForMarket(market));
        log.info("Initialized new trading bot for market: {} with position: {}", market, newBot.getPosition());

        return ResponseEntity.ok(ApiResponse.created("Trading bot successfully created for market: " + market, newBot));
    }
}