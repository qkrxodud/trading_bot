package com.tradingbot.domain.exception;

/**
 * 트레이딩 봇 관련 예외의 기본 클래스
 */
public abstract class TradingBotException extends RuntimeException {

    protected TradingBotException(String message) {
        super(message);
    }

    protected TradingBotException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * 사용자에게 표시할 친화적인 메시지를 반환합니다
     */
    public abstract String getUserFriendlyMessage();

    /**
     * 에러 코드를 반환합니다
     */
    public abstract String getErrorCode();
}