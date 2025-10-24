package com.tradingbot.domain.exception;

import com.tradingbot.domain.model.BotPositionState;

/**
 * 잘못된 포지션 상태에서 주문을 시도할 때 발생하는 예외
 */
public class InvalidPositionStateException extends TradingBotException {

    private final String market;
    private final BotPositionState currentPosition;
    private final String attemptedAction;

    public InvalidPositionStateException(String market, BotPositionState currentPosition, String attemptedAction) {
        super(String.format("Invalid position state for %s action: current position is %s for market %s",
                attemptedAction, currentPosition, market));
        this.market = market;
        this.currentPosition = currentPosition;
        this.attemptedAction = attemptedAction;
    }

    @Override
    public String getUserFriendlyMessage() {
        if ("buy".equals(attemptedAction)) {
            return String.format("%s 종목에서 이미 매수 포지션을 보유하고 있어 추가 매수할 수 없습니다.", market);
        } else if ("sell".equals(attemptedAction)) {
            return String.format("%s 종목에서 보유한 포지션이 없어 매도할 수 없습니다.", market);
        }
        return String.format("%s 종목의 현재 포지션 상태(%s)에서는 %s 작업을 수행할 수 없습니다.",
                market, getKoreanPositionName(currentPosition), attemptedAction);
    }

    @Override
    public String getErrorCode() {
        return "INVALID_POSITION_STATE";
    }

    private String getKoreanPositionName(BotPositionState position) {
        return switch (position) {
            case NONE -> "포지션 없음";
            case LONG -> "매수 포지션";
        };
    }

    public String getMarket() {
        return market;
    }

    public BotPositionState getCurrentPosition() {
        return currentPosition;
    }

    public String getAttemptedAction() {
        return attemptedAction;
    }
}