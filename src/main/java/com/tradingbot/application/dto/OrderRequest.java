package com.tradingbot.application.dto;

import com.tradingbot.domain.model.OrderSide;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@Builder
public class OrderRequest {
    private final String market;
    private final OrderSide side;
    private final BigDecimal price;
    private final BigDecimal volume;

    @Builder
    private OrderRequest(String market, OrderSide side, BigDecimal price, BigDecimal volume) {
        this.market = market;
        this.side = side;
        this.price = price;
        this.volume = volume;
    }

    public static OrderRequest buyOrder(String market, BigDecimal price, BigDecimal volume) {
        return OrderRequest.builder()
                .market(market)
                .side(OrderSide.BUY)
                .price(price)
                .volume(volume)
                .build();
    }

    public static OrderRequest sellOrder(String market, BigDecimal price, BigDecimal volume) {
        return OrderRequest.builder()
                .market(market)
                .side(OrderSide.SELL)
                .price(price)
                .volume(volume)
                .build();
    }

    public static OrderRequest of(String market, OrderSide side, BigDecimal price, BigDecimal volume) {
        return OrderRequest.builder()
                .market(market)
                .side(side)
                .price(price)
                .volume(volume)
                .build();
    }

    public static OrderRequest buyOrder(String market, double price, double volume) {
        return buyOrder(market, BigDecimal.valueOf(price), BigDecimal.valueOf(volume));
    }

    public static OrderRequest sellOrder(String market, double price, double volume) {
        return sellOrder(market, BigDecimal.valueOf(price), BigDecimal.valueOf(volume));
    }

    public boolean isBuyOrder() {
        return side.isBuy();
    }

    public boolean isSellOrder() {
        return side.isSell();
    }
}