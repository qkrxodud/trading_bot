package com.tradingbot.presentation.controller;

import com.tradingbot.application.service.TradingService;
import com.tradingbot.domain.model.TradingBot;
import com.tradingbot.domain.repository.TradingBotRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import reactor.core.publisher.Mono;

import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class TradingBotControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TradingService tradingService;

    @MockitoBean
    private TradingBotRepository tradingBotRepository;

    @BeforeEach
    void setUp() {
        reset(tradingService, tradingBotRepository);
    }

    @Test
    @DisplayName("트레이더가 특정 마켓에 대해 수동으로 매매 신호를 처리할 수 있다")
    void shouldProcessTradingSignalManually() throws Exception {
        // given
        String market = "KRW-BTC";
        when(tradingService.processTradingSignal(market))
                .thenReturn(Mono.empty());

        // when & then
        mockMvc.perform(post("/api/trading-bot/process/{market}", market))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"))
                .andExpect(jsonPath("$.message").value("Trading signal processed for market: " + market))
                .andExpect(jsonPath("$.data").value(market));

        verify(tradingService, times(1)).processTradingSignal(market);
    }

    @Test
    @DisplayName("트레이더가 운영 중인 트레이딩 봇의 현재 포지션 상태를 조회할 수 있다")
    void shouldReturnBotStatusWhenBotExists() throws Exception {
        // given
        String market = "KRW-BTC";
        TradingBot bot = TradingBot.createForMarket(market);
        when(tradingBotRepository.findByMarket(market))
                .thenReturn(Optional.of(bot));

        // when & then
        mockMvc.perform(get("/api/trading-bot/status/{market}", market))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("success"))
                .andExpect(jsonPath("$.data.market").value(market))
                .andExpect(jsonPath("$.data.position").value("NONE"));
    }

    @Test
    @DisplayName("존재하지 않는 마켓의 트레이딩 봇 상태 조회 시 404 에러를 반환한다")
    void shouldReturn404WhenBotNotExists() throws Exception {
        // given
        String market = "KRW-ETH";
        when(tradingBotRepository.findByMarket(market))
                .thenReturn(Optional.empty());

        // when & then
        mockMvc.perform(get("/api/trading-bot/status/{market}", market))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value("not_found"))
                .andExpect(jsonPath("$.message").value("Trading bot not found for market: " + market));
    }

    @Test
    @DisplayName("트레이더가 새로운 마켓에 대해 트레이딩 봇을 생성하고 초기화할 수 있다")
    void shouldInitializeNewBot() throws Exception {
        // given
        String market = "KRW-ADA";
        TradingBot newBot = TradingBot.createForMarket(market);

        when(tradingBotRepository.findByMarket(market))
                .thenReturn(Optional.empty());
        when(tradingBotRepository.saveOrUpdate(any(TradingBot.class)))
                .thenReturn(newBot);

        // when & then
        mockMvc.perform(post("/api/trading-bot/initialize/{market}", market))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("created"))
                .andExpect(jsonPath("$.data.market").value(market))
                .andExpect(jsonPath("$.data.position").value("NONE"));

        verify(tradingBotRepository, times(1)).saveOrUpdate(any(TradingBot.class));
    }

    @Test
    @DisplayName("잘못된 마켓 형식으로 요청 시 서비스가 처리한다")
    void shouldProcessInvalidMarketFormat() throws Exception {
        // given
        String invalidMarket = "INVALID-FORMAT";
        when(tradingService.processTradingSignal(invalidMarket))
                .thenReturn(Mono.empty());

        // when & then
        mockMvc.perform(post("/api/trading-bot/process/{market}", invalidMarket))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("존재하지 않는 마켓의 봇 상태 조회 시 404 에러를 반환한다")
    void shouldReturnNotFoundForNonExistentMarketStatus() throws Exception {
        // given
        String market = "KRW-NONEXISTENT";
        when(tradingBotRepository.findByMarket(market))
                .thenReturn(Optional.empty());

        // when & then
        mockMvc.perform(get("/api/trading-bot/status/{market}", market))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value("not_found"))
                .andExpect(jsonPath("$.message").value("Trading bot not found for market: " + market));
    }

    @Test
    @DisplayName("null 마켓으로 요청 시 400 에러를 반환한다")
    void shouldReturnBadRequestForNullMarket() throws Exception {
        // when & then
        mockMvc.perform(post("/api/trading-bot/initialize/{market}", " "))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("서비스에서 예외 발생 시 적절한 에러 응답을 반환한다")
    void shouldHandleServiceExceptions() throws Exception {
        // given
        String market = "KRW-BTC";
        when(tradingService.processTradingSignal(market))
                .thenReturn(Mono.error(new RuntimeException("Service error")));

        // when & then
        mockMvc.perform(post("/api/trading-bot/process/{market}", market))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.error").value("INTERNAL_SERVER_ERROR"))
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("시스템에 일시적인 문제가 발생했습니다")));
    }

    @Test
    @DisplayName("이미 운영 중인 마켓의 트레이딩 봇 초기화 시 기존 봇 정보를 반환한다")
    void shouldReturnExistingBotWhenInitialize() throws Exception {
        // given
        String market = "KRW-XRP";
        TradingBot existingBot = TradingBot.createForMarket(market);

        when(tradingBotRepository.findByMarket(market))
                .thenReturn(Optional.of(existingBot));

        // when & then
        mockMvc.perform(post("/api/trading-bot/initialize/{market}", market))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("already_exists"))
                .andExpect(jsonPath("$.data.market").value(market))
                .andExpect(jsonPath("$.data.position").value("NONE"));

        verify(tradingBotRepository, never()).saveOrUpdate(any(TradingBot.class));
    }
}