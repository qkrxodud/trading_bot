#  트레이딩 봇 (Trading Bot)
실시간 시세 데이터를 활용한 5/20 이동평균선 교차 전략 기반의 자동 트레이딩 봇입니다.

## 프로젝트 개요
업비트의 공개 API를 활용하여 실시간 시세를 수집하고, 5/20 이동평균선 교차 전략을 통해 매수/매도 신호를 판단하여 자동으로 주문을 처리합니다.

###  핵심 기능

- **실시간 시세 수집**: 업비트 REST API를 통한 분단위 캔들 데이터 수집
- **5/20 이동평균선 교차 전략**: 골든크로스/데드크로스 기반 매매 신호 생성
- **자동 주문 처리**: 매매 신호 발생 시 자동 주문 실행 및 트랜잭션 관리
- **봇 상태 관리**: NONE(초기/매도)/LONG(매수) 포지션 상태 관리
- **텔레그램 알림**: 골든크로스/데드크로스 및 주문 실행 결과 실시간 알림
- **REST API**: 수동 신호 처리 및 봇 상태 조회 기능
- **클린 아키텍처**: 도메인-인프라 분리로 높은 유지보수성 확보

## 기술 스택

### Core Framework
- **Spring Boot**: 3.5.6
- **Java**: 21 (GraalVM 21.0.8)
- **Spring Data JPA**: 데이터 영속성 관리
- **Spring WebFlux**: 비동기 HTTP 클라이언트
- **H2 Database**: 인메모리 데이터베이스
- **Lombok**: 보일러플레이트 코드 감소

### Build & Test
- **Gradle**: 빌드 도구
- **JUnit 5**: 테스트 프레임워크
- **AssertJ**: 테스트 어설션
- **Mockito**: 모킹 프레임워크

## 아키텍처 설계

### 클린 아키텍처 & DDD 기반 패키지 구조

```
src/main/java/com/tradingbot/
├── domain/                     # 도메인 계층 (핵심 비즈니스 로직)
│   ├── model/                  # 엔티티, 값 객체
│   │   ├── TradingBot.java     # 트레이딩 봇 도메인 엔티티
│   │   ├── TradeDecision.java  # 거래 결정 값 객체 (TradingBot 내부)
│   │   ├── Price.java          # 가격 값 객체
│   │   ├── MovingAverageSignal.java  # 이동평균 신호 값 객체
│   │   └── BotPositionState.java     # 봇 포지션 상태
│   ├── repository/             # 리포지토리 인터페이스
│   │   ├── TradingBotRepository.java
│   │   └── CandleRepository.java
│   ├── service/                # 도메인 서비스
│   │   ├── MovingAverageCalculator.java
│   │   └── OrderApiClient.java
│   └── exception/              # 도메인 예외
│       ├── TradingBotException.java
│       ├── TradingBotNotFoundException.java
│       └── InvalidMarketException.java
├── application/                # 애플리케이션 계층 (유스케이스)
│   ├── service/                # 애플리케이션 서비스
│   │   ├── TradingService.java
│   │   ├── TradingBotExecutionManager.java
│   │   ├── TradingBotScheduler.java
│   │   └── OrderExecutionManager.java
│   └── dto/                    # DTO
├── infrastructure/             # 인프라 계층 (외부 연동)
│   ├── persistence/            # JPA 구현체
│   │   ├── TradingBotJpaEntity.java    # JPA 엔티티
│   │   ├── CandleJpaEntity.java
│   │   └── TradingBotJpaRepository.java
│   ├── config/                 # 설정 클래스
│   │   ├── TradingBotConfig.java
│   │   └── SchedulingConfig.java
│   └── upbit/                  # 업비트 API 연동
│       ├── UpbitPriceCollector.java
│       └── MockOrderApiClient.java
└── presentation/               # 프레젠테이션 계층 (API)
    ├── controller/             # REST 컨트롤러
    │   └── TradingBotController.java
    └── dto/                    # API DTO
        └── ApiResponse.java
```

### 계층별 의존성 방향
```
Presentation → Application → Domain ← Infrastructure
```

**핵심 원칙**: 도메인이 인프라에 의존하지 않는 클린 아키텍처 구현

##  핵심 설계 특징

### 1. 도메인-인프라 완전 분리 아키텍처

#### TradingBot 도메인 모델
```java
// 순수 도메인 객체 (JPA 의존성 없음)
public class TradingBot {
    private final String market;
    private BotPositionState position;
    private TradeDecision tradeDecision; // 내부 클래스로 응집성 향상

    // 도메인 로직만 포함
    public void initTradeDecision(MovingAverageSignal signal) {
        this.tradeDecision = TradeDecision.from(signal);
    }

    public void executeBuyOrder(BigDecimal price) {
        validateBuyOrder();
        this.position = BotPositionState.LONG;
    }
}
```

#### JPA 엔티티 분리
```java
// 인프라 계층의 JPA 엔티티
@Entity
public class TradingBotJpaEntity {
    @Id private Long id;
    @Column private String market;
    @Enumerated private BotPositionState position;
    // DB 매핑만 담당

    public static TradingBotJpaEntity from(TradingBot tradingBot) {
        // 도메인 → JPA 변환
    }

    public TradingBot toDomain() {
        // JPA → 도메인 변환
    }
}
```

### 2. 이동평균선 교차 전략의 정확성 보장

#### 교차 감지 알고리즘
```java
// MovingAverageCalculator 도메인 서비스
if (prevShortMA.compareTo(prevLongMA) <= 0 &&
    shortMA.compareTo(longMA) > 0) {
    return MovingAverageSignal.goldenCross(market, shortMA, longMA, currentPrice);
}
if (prevShortMA.compareTo(prevLongMA) >= 0 &&
    shortMA.compareTo(longMA) < 0) {
    return MovingAverageSignal.deadCross(market, shortMA, longMA, currentPrice);
}
```

#### BigDecimal 사용으로 정밀도 보장
- 부동소수점 오차 방지
- 정확한 금융 계산

### 3. 트랜잭션 안전성 및 원자성 보장

#### 트랜잭션 관리
- API 호출과 DB 업데이트의 원자적 처리
- 주문 실패 시 롤백으로 데이터 일관성 보장

#### 상태 검증 및 예외 처리
- 도메인 레벨에서의 비즈니스 규칙 검증

### 4. 확장 가능한 인터페이스 설계

####  외부 시스템 추상화
- `OrderApiClient` 인터페이스로 다양한 거래소 지원
- `TradingBotRepository` 인터페이스로 데이터베이스 독립성
- 설정 기반 이동평균 기간 변경 가능

## 테스트 전략

###  TDD 기반 개발
#### Red-Green-Refactor 사이클 준수
1. **Red**: 실패하는 테스트 먼저 작성
2. **Green**: 테스트를 통과하는 최소 코드 구현
3. **Refactor**: 코드 품질 개선

### 🔧 Fake 기반 테스트 전략

#### Fake vs Mock 선택 기준
**Fake 사용** (메인 전략)
- 빠른 테스트 실행
- 상태 기반 검증
- 실제 동작과 유사

**Mock 사용** (제한적)
- 외부 API 연동 (UpbitPriceCollector)
- 행위 검증이 필수적인 경우

## 실행 방법

### 사전 요구사항
- **Java**: 21 이상
- **Gradle**: 8.14.3 (Wrapper 포함)
- **메모리**: 최소 512MB

### 1. 프로젝트 빌드
```bash
./gradlew build
```

### 2. 애플리케이션 실행
```bash
./gradlew bootRun
```

### 3. 테스트 실행
```bash
# 전체 테스트 실행
./gradlew test

# 특정 테스트 클래스 실행
./gradlew test --tests "TradingServiceTest"

# 테스트 결과 확인
open build/reports/tests/test/index.html
```

### 4. 코드 품질 확인
```bash
# 테스트 커버리지 확인
./gradlew jacocoTestReport
open build/reports/jacoco/test/html/index.html

# 코드 스타일 검사 (옵션)
./gradlew checkstyleMain checkstyleTest
```

## API 엔드포인트

### 수동 트레이딩 신호 처리
```bash
POST /api/trading-bot/process/{market}
# 예시: curl -X POST "http://localhost:8080/api/trading-bot/process/KRW-BTC"
```
**기능**: 해당 마켓의 현재 시세를 분석하여 매매 신호 생성 및 주문 처리

### 봇 상태 조회
```bash
GET /api/trading-bot/status/{market}
# 예시: curl "http://localhost:8080/api/trading-bot/status/KRW-BTC"
```
**응답 예시**:
```json
{
  "success": true,
  "data": {
    "market": "KRW-BTC",
    "position": "LONG",
    "lastTradePrice": "50000.0",
    "lastTradeType": "BUY"
  }
}
```

### 봇 초기화
```bash
POST /api/trading-bot/initialize/{market}
# 예시: curl -X POST "http://localhost:8080/api/trading-bot/initialize/KRW-BTC"
```
**기능**: 새로운 마켓에 대한 트레이딩 봇 생성

## 자동 스케줄링

### 스케줄 설정
- **실행 주기**: 1분마다 (60초)
- **대상 마켓**: KRW-BTC (기본값)
- **실행 흐름**:
  1. 업비트 API에서 최신 캔들 데이터 수집 (25개)
  2. 5/20 이동평균선 계산
  3. 골든크로스/데드크로스 신호 감지
  4. 매매 신호 발생 시 자동 주문 실행
  5. 봇 상태 업데이트

## 텔레그램 알림 기능

### 🤖 봇 설정
**봇 초대 링크**: https://t.me/Usdt_trading_bot

### 📱 알림 기능
- **골든크로스 발생**: 5일선이 20일선을 상향 돌파할 때 매수 신호 알림
- **데드크로스 발생**: 5일선이 20일선을 하향 돌파할 때 매도 신호 알림
- **주문 실행 결과**: 매수/매도 주문 성공/실패 결과 알림

### 🔧 이벤트 기반 비동기 처리
- **@EventListener**: 도메인 이벤트 기반 알림 발송
- **@Async**: 별도 스레드풀에서 비동기 처리로 메인 로직에 영향 없음
- **에러 핸들링**: 텔레그램 전송 실패 시에도 트레이딩 로직 정상 동작

### 📋 알림 예시
```
🔥 **골든크로스 발생!** 🔥

📈 종목: KRW-BTC
⏰ 시간: 2024-10-19 21:30:45
📊 차트: 5분/20분 이동평균
💰 매수 신호가 감지되었습니다!

#골든크로스 #매수신호 #트레이딩봇
```

## 설정

### application.yml
```yaml
tradingbot:
  upbit:
    websocket-url: wss://api.upbit.com/websocket/v1
    rest-api-url: https://api.upbit.com/v1
  strategy:
    moving-average:
      short-period: 5    # 단기 이동평균
      long-period: 20    # 장기 이동평균
  order:
    default-volume: 0.01 # 기본 주문 수량
    retry-count: 3       # 재시도 횟수

# 텔레그램 설정
telegram:
  bot-token: YOUR_BOT_TOKEN      # 텔레그램 봇 토큰
  chat-id: YOUR_CHAT_ID          # 텔레그램 채팅 ID
  enabled: true                  # 알림 활성화 여부
```

