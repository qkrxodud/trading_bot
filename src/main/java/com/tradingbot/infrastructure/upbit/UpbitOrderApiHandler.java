package com.tradingbot.infrastructure.upbit;

import com.tradingbot.application.dto.OrderRequest;
import com.tradingbot.application.dto.OrderResponse;
import com.tradingbot.domain.service.OrderApiHandler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class UpbitOrderApiHandler implements OrderApiHandler {

    @Override
    public OrderResponse placeOrder(OrderRequest request) {
        // 업비트 API 실제 주문 로직은 향후 구현
        // 현재는 테스트용 Mock 동작
        log.info("Placing order: {} {} {} at price {}",
                request.getMarket(), request.getSide(), request.getVolume(), request.getPrice());

        return OrderResponse.success("MOCK_ORDER_" + System.currentTimeMillis());
    }
}