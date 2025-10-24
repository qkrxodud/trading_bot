package com.tradingbot.domain.exception;

/**
 * 유효하지 않은 마켓 정보로 트레이딩 봇을 생성하려 할 때 발생하는 예외
 */
public class InvalidMarketException extends TradingBotException {

    private final String providedMarket;

    public InvalidMarketException(String providedMarket) {
        super(String.format("Invalid market format or null value provided: %s", providedMarket));
        this.providedMarket = providedMarket;
    }

    @Override
    public String getUserFriendlyMessage() {
        if (providedMarket == null) {
            return "거래 종목이 지정되지 않았습니다. 유효한 종목 코드를 입력해주세요.";
        }
        if (providedMarket.trim().isEmpty()) {
            return "거래 종목 코드가 비어있습니다. 유효한 종목 코드를 입력해주세요. (예: KRW-BTC)";
        }
        return String.format("유효하지 않은 종목 코드입니다: %s. KRW-BTC와 같은 형식으로 입력해주세요.", providedMarket);
    }

    @Override
    public String getErrorCode() {
        return "INVALID_MARKET";
    }

    public String getProvidedMarket() {
        return providedMarket;
    }
}