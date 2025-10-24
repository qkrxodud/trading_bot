package com.tradingbot.application.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class OrderResponse {
    private final boolean success;
    private final String uuid;

    @Builder
    private OrderResponse(boolean success, String uuid) {
        this.success = success;
        this.uuid = uuid;
    }

    public static OrderResponse success(String uuid) {
        return OrderResponse.builder()
                .success(true)
                .uuid(uuid)
                .build();
    }

    public static OrderResponse failure() {
        return OrderResponse.builder()
                .success(false)
                .uuid(null)
                .build();
    }

    public static OrderResponse failure(String errorMessage) {
        return OrderResponse.builder()
                .success(false)
                .uuid(errorMessage)
                .build();
    }

    public boolean isSuccess() {
        return success;
    }

    public boolean isFailure() {
        return !success;
    }

    public String getErrorMessage() {
        return isFailure() ? uuid : null;
    }
}