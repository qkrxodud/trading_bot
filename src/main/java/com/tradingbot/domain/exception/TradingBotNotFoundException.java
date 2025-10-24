package com.tradingbot.domain.exception;

/**
 * 요청한 마켓에 대한 트레이딩 봇을 찾을 수 없을 때 발생하는 예외
 */
public class TradingBotNotFoundException extends TradingBotException {

    private final String market;

    public TradingBotNotFoundException(String market) {
        super(String.format("Trading bot not found for the specified market: %s", market));
        this.market = market;
    }

    @Override
    public String getUserFriendlyMessage() {
        return String.format("%s 종목에 대한 트레이딩 봇이 존재하지 않습니다. 먼저 봇을 생성해주세요.", market);
    }

    @Override
    public String getErrorCode() {
        return "BOT_NOT_FOUND";
    }

    public String getMarket() {
        return market;
    }
}