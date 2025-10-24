package com.tradingbot.infrastructure.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "tradingbot.telegram")
@Getter
@Setter
public class TelegramProperties {

    private String botToken;
    private String chatId;
    private boolean enabled = true;
}