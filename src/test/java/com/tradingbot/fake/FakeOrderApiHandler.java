package com.tradingbot.fake;

import com.tradingbot.application.dto.OrderRequest;
import com.tradingbot.application.dto.OrderResponse;
import com.tradingbot.domain.service.OrderApiHandler;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class FakeOrderApiHandler implements OrderApiHandler {

    private boolean shouldSucceed = true;
    private final List<OrderRequest> orderHistory = new ArrayList<>();

    @Override
    public OrderResponse placeOrder(OrderRequest request) {
        if (Objects.isNull(request)) {
            throw new IllegalArgumentException("Order request cannot be null");
        }

        orderHistory.add(request);

        if (!shouldSucceed) {
            return OrderResponse.failure("Order execution failed");
        }

        String uuid = "FAKE_ORDER_" + UUID.randomUUID();
        return OrderResponse.success(uuid);
    }

    // 실패 모드로 변경합니다
    public void changeToFailureMode() {
        this.shouldSucceed = false;
    }

    // 성공 모드로 변경합니다
    public void changeToSuccessMode() {
        this.shouldSucceed = true;
    }

    public List<OrderRequest> getOrderHistory() {
        return new ArrayList<>(orderHistory);
    }

    public void clear() {
        orderHistory.clear();
        shouldSucceed = true;
    }
}