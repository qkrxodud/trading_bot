package com.tradingbot.domain.service;

import com.tradingbot.application.dto.OrderRequest;
import com.tradingbot.application.dto.OrderResponse;

public interface OrderApiHandler {
    OrderResponse placeOrder(OrderRequest request);
}