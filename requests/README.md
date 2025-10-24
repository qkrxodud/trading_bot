# 트레이딩 봇 API 가이드

## 개요

이 문서는 자동 매매 트레이딩 봇 시스템의 REST API 사용법을 설명합니다.
이동평균선 골든크로스/데드크로스 신호를 기반으로 자동 매매를 수행하는 봇을 관리할 수 있습니다.

## 시스템 아키텍처

### 기술적 지표
- **이동평균선 크로스오버**: 단기(5일) 이동평균선과 장기(20일) 이동평균선의 교차점 분석
- **골든크로스**: 단기 이평선이 장기 이평선을 상향 돌파 → 매수 신호
- **데드크로스**: 단기 이평선이 장기 이평선을 하향 돌파 → 매도 신호

### 트레이딩 봇 상태
- **NONE**: 포지션 없음 (매수 가능)
- **LONG**: 매수 포지션 보유 (매도 가능)

## API 엔드포인트

| 메서드 | 경로 | 설명 | 비고 |
|--------|------|------|------|
| POST | `/api/trading-bot/initialize/{market}` | 새로운 종목에 트레이딩 봇 생성 | 최초 1회 실행 |
| GET | `/api/trading-bot/status/{market}` | 봇의 현재 포지션 상태 조회 | 실시간 확인 |
| POST | `/api/trading-bot/process/{market}` | 수동으로 매매 신호 처리 실행 | 테스트/디버깅용 |

## 사용 방법

### 1. cURL 명령어

#### 트레이딩 봇 초기화
```bash
# 비트코인 거래 봇 생성
curl -X POST http://localhost:8080/api/trading-bot/initialize/KRW-BTC

# 이더리움 거래 봇 생성
curl -X POST http://localhost:8080/api/trading-bot/initialize/KRW-ETH
```

#### 봇 상태 조회
```bash
# 현재 포지션 상태 확인
curl http://localhost:8080/api/trading-bot/status/KRW-BTC

# 여러 종목 상태 확인
curl http://localhost:8080/api/trading-bot/status/KRW-ETH
```

#### 수동 매매 신호 처리
```bash
# 현재 시점의 이동평균 분석 후 매매 실행
curl -X POST http://localhost:8080/api/trading-bot/process/KRW-BTC
```

### 2. HTTP 파일 사용 (IDE)

프로젝트의 `requests/` 디렉토리에서 제공하는 HTTP 파일들:

- `1-initialize-bot.http`: 봇 초기화
- `2-get-status.http`: 봇 상태 조회
- `3-process-signal.http`: 거래 신호 처리

IntelliJ IDEA나 VSCode에서 바로 실행 가능합니다.

## API 응답 예시

### 1. 봇 초기화 성공
```json
{
  "status": "created",
  "message": "Trading bot successfully created for market: KRW-BTC",
  "bot": {
    "id": 1,
    "market": "KRW-BTC",
    "position": "NONE",
    "lastOrderPrice": null
  }
}
```

### 2. 기존 봇이 있는 경우
```json
{
  "status": "already_exists",
  "message": "Trading bot already exists for market: KRW-BTC",
  "bot": {
    "id": 1,
    "market": "KRW-BTC",
    "position": "LONG",
    "lastOrderPrice": 45000000
  }
}
```

### 3. 봇 상태 조회 성공
```json
{
  "market": "KRW-BTC",
  "position": "LONG",
  "lastOrderPrice": 45000000,
  "createdAt": "2024-10-18T08:30:00",
  "updatedAt": "2024-10-18T09:15:30"
}
```

### 4. 매매 신호 처리 성공
```json
{
  "status": "success",
  "message": "Trading signal processed for market: KRW-BTC",
  "market": "KRW-BTC"
}
```

### 5. 에러 응답 (봇 없음)
```json
{
  "error": "Bot Not Found",
  "message": "Trading bot not found for market 'KRW-ETH'. Please initialize the bot first.",
  "market": "KRW-ETH",
  "timestamp": "2024-10-18T10:00:00.000Z"
}
```

## 일반적인 사용 시나리오

### 시나리오 1: 새로운 종목 트레이딩 시작
```bash
# 1. 봇 생성
curl -X POST http://localhost:8080/api/trading-bot/initialize/KRW-BTC

# 2. 상태 확인
curl http://localhost:8080/api/trading-bot/status/KRW-BTC

# 3. 수동 신호 처리 (테스트)
curl -X POST http://localhost:8080/api/trading-bot/process/KRW-BTC
```

### 시나리오 2: 기존 봇 상태 모니터링
```bash
# 주기적으로 포지션 상태 확인
curl http://localhost:8080/api/trading-bot/status/KRW-BTC
curl http://localhost:8080/api/trading-bot/status/KRW-ETH
```

## 매매 신호 로직

### 골든크로스 매수 조건
1. 과거 시점: 단기 이평선 ≤ 장기 이평선
2. 현재 시점: 단기 이평선 > 장기 이평선
3. 봇 상태: NONE (포지션 없음)
4. → **자동 매수 주문 실행**

### 데드크로스 매도 조건
1. 과거 시점: 단기 이평선 ≥ 장기 이평선
2. 현재 시점: 단기 이평선 < 장기 이평선
3. 봇 상태: LONG (매수 포지션 보유)
4. → **자동 매도 주문 실행**

## 문제 해결

### 404 오류 (Bot Not Found)
**원인**: 해당 종목에 대한 트레이딩 봇이 생성되지 않음
**해결**: 먼저 `POST /api/trading-bot/initialize/{market}` 호출

### 매매 신호가 발생하지 않는 경우
**원인**:
- 충분한 과거 데이터가 없음 (최소 21개 캔들 필요)
- 이동평균선 교차가 발생하지 않음
**확인**: 애플리케이션 로그에서 이동평균 계산 결과 확인

### 주문 실행 실패
**원인**:
- 거래소 API 연동 오류
- 계좌 잔고 부족
- 네트워크 연결 문제
**확인**: 애플리케이션 로그에서 상세 오류 메시지 확인

## 개발 환경 설정

### 애플리케이션 실행
```bash
# Gradle로 실행
./gradlew bootRun

# 또는 JAR 파일 실행
java -jar build/libs/trading-bot-0.0.1-SNAPSHOT.jar
```

### 데이터베이스 확인 (H2 Console)
- URL: http://localhost:8080/h2-console
- JDBC URL: `jdbc:h2:mem:testdb`
- User: `sa`
- Password: (빈 값)

### 로그 레벨 설정
```yaml
# application.yml
logging:
  level:
    com.tradingbot: DEBUG
    org.hibernate.SQL: DEBUG
```

## 기술 스택

- **Backend**: Spring Boot 3.5.6, Spring Data JPA
- **Database**: H2 (개발)
- **API**: 업비트 REST API
- **Build**: Gradle
- **Java**: 21