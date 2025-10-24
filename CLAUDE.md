Spring Boot 프로젝트 개발 가이드
📋 프로젝트 개요
이 문서는 Spring Boot 기반 프로젝트의 기술 스택, 개발 규칙, 그리고 TDD 기반 개발 프로세스를 정의합니다.

🛠 기술 스택
Core Framework

Spring Boot: 3.5.6
Spring Web: RESTful API 개발
Spring Data JPA: 데이터 영속성 관리
Lombok: 보일러플레이트 코드 감소
H2 Database: 인메모리 데이터베이스 (개발/테스트용)

Build Tool

Gradle 

Java Version

Java 21 권장


📐 프로젝트 구조
```
src/
├── main/
│   ├── java/
│   │   └── com.example.project/
│   │       ├── domain/              # 도메인 모델 (DDD)
│   │       │   ├── model/           # 엔티티, 값 객체
│   │       │   ├── repository/      # 리포지토리 인터페이스
│   │       │   └── service/         # 도메인 서비스
│   │       ├── application/         # 애플리케이션 서비스
│   │       │   ├── service/         # 유스케이스 구현
│   │       │   └── dto/             # DTO
│   │       ├── infrastructure/      # 인프라 계층
│   │       │   ├── persistence/     # JPA 구현체
│   │       │   └── config/          # 설정 클래스
│   │       └── presentation/        # 프레젠테이션 계층
│   │           └── controller/      # REST 컨트롤러
│   └── resources/
│       ├── application.yml          # 설정 파일
│       └── schema.sql               # 스키마 정의 (옵션)
└── test/
└── java/
└── com.example.project/
├── domain/              # 도메인 단위 테스트
├── application/         # 서비스 통합 테스트
├── presentation/        # 컨트롤러 테스트
└── fake/                # Fake 구현체
├── FakeUserRepository.java
├── FakePaymentGateway.java
└── ...
```

🎯 개발 규칙
1. 패키지 관리

새 패키지 추가 시 기존 패키지와 충돌 여부 확인

패키지명이 중복되거나 의존성 순환이 발생하지 않도록 검증
계층 간 의존성 방향 준수: Presentation → Application → Domain ← Infrastructure



2. 테스트 커버리지

목표: 90% 이상 유지

JaCoCo 플러그인 활용하여 커버리지 측정
빌드 시 커버리지 미달 시 실패 처리



gradle// build.gradle 예시
```
jacoco {
    toolVersion = "0.8.10"
}

jacocoTestCoverageVerification {
    violationRules {
        rule {
            limit {
                 minimum = 0.90
            }
        }
    }
}
```
3. TDD 사이클 준수
   🔴 Red Phase - 실패하는 테스트 작성

구현 전 테스트 먼저 작성
요구사항을 테스트 코드로 표현
테스트 실행 시 실패 확인 (컴파일 에러 또는 assertion 실패)

```java
@Test
@DisplayName("사용자 등록 시 이메일 중복 검증")
void shouldThrowExceptionWhenDuplicateEmail() {
    // given
    FakeUserRepository fakeUserRepository = new FakeUserRepository();
    UserService userService = new UserService(fakeUserRepository);
    
    String duplicateEmail = "test@example.com";
    fakeUserRepository.save(new User(duplicateEmail, "John"));
    
    // when & then
    assertThatThrownBy(() -> userService.register(duplicateEmail, "Jane"))
        .isInstanceOf(DuplicateEmailException.class);
}
```
🟢 Green Phase - 테스트 통과하는 최소 코드 작성

테스트를 통과시키는 가장 단순한 구현
불필요한 추상화나 최적화 지양

```java
public class UserService {
private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }
    
    public void register(String email, String name) {
        if (userRepository.existsByEmail(email)) {
            throw new DuplicateEmailException();
        }
        userRepository.save(new User(email, name));
    }
}
```
🔵 Refactor Phase - 코드 품질 개선

중복 제거
변수명, 메서드명 개선
디자인 패턴 적용
테스트는 여전히 통과해야 함

4. 실제 개발 순서

기능 요구사항 분석

유저 스토리 기반 요구사항 도출


테스트 작성 (Red Phase)

단위 테스트: 도메인 로직 (Fake 사용)
통합 테스트: API 엔드포인트


실패 확인

테스트 실행 → 실패 확인


최소 구현 (Green Phase)

테스트 통과를 위한 코드 작성


리팩토링 (Refactor Phase)

코드 품질 향상


반복

- 추가적으로 정확한 계산을 위해서 Double을 쓰지말고 Bigdecimal을 사용해조 부동소수점 문제가 발생되니까.
- 생성자 대신에 정적팩터리 메소드 패턴으로 좀 더 명학화게 작성되게 해줘
- 정적 팩터리 메소드를 사용할때는 아래와 같은 형식으로 작성해줘.
```java
@Builder
    private AddressJpaEntity(Long id, String sido, String sigungu) {
        this.id = id;
        this.sido = sido;
        this.sigungu = sigungu;
    }

    public static AddressJpaEntity from(String[] record) {
        return AddressJpaEntity.builder()
                .sido(record[0])
                .sigungu(record[1])
                .build();
    }

```
- 주석은 영어말고 한글로 작성해줘
- 로그는 누구나 읽기 쉬운 영어로 작성해주고
- set은 안써줫으면 좋겠어 값을 초기에 셋팅하는 것인지 변경하는지 헷갈리니까 > 정적팩토리메서드에서 넣던가, 꼭 변경해야 되는 값이면 change함수로 해줘
- Enum값을 체크하는 거라면 Enum 객체에게 물어봐서 진행하는 것으로해줘
- if를 체크할때 !라면 라이브러리에 아니라는 함수가 있으면, 사용하고 아니면 직접 만들어줘 ex) Objects.isNull(), Objects.nonNull()
- 중첩 if 문이 있으면, 함수로 빼서 최대한 단일 if문으로 진행 될 수 있게해줘
- 사용하지 않는 함수나 import는 주기적으로 확인한다음 삭제해줘
- if ~ else 대신에 얼리 리턴으로 최대한 사용해줘
- 변하면 안되는 값은 final을 붙여서 안정적으로 동작되게 해줘
- 함수 위치는 호출순서를 최대한 맞춰서 위에서 아래로 작성해줘
- 테스트 코드는 Assertions.assert 사용해서 값이 맞는지 확인까지해줘
- 모든 테스트 코드는 @DisplayName을 도메인을 녹여서 사람이 빠르게 읽을수 있도록 명시해줘

새로운 요구사항에 대해 1~5 반복
----
🏗 DDD 기반 설계 원칙
1. 도메인 중심 설계

엔티티와 값 객체 구분

Entity: 식별자를 가진 객체
Value Object: 속성으로만 정의되는 불변 객체



```java
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Order {
@Id
@GeneratedValue(strategy = GenerationType.IDENTITY)
private Long id;

    @Embedded
    private Money totalAmount; // Value Object
    
    @Embedded
    private OrderStatus status; // Value Object
    
    public void cancel() {
        if (!status.isCancellable()) {
            throw new IllegalStateException("취소 불가능한 상태입니다.");
        }
        this.status = OrderStatus.CANCELLED;
    }
}
```
2. 인터페이스 기반 확장성

중요한 로직은 인터페이스로 추상화
구현체는 인프라 계층에 위치
```java
// domain/service
public interface PaymentGateway {
PaymentResult process(PaymentRequest request);
}

// infrastructure/payment
@Component
public class TossPaymentGateway implements PaymentGateway {
@Override
public PaymentResult process(PaymentRequest request) {
// Toss API 연동
}
}
```
3. 리포지토리 패턴

도메인 계층에는 인터페이스만 정의
JPA 구현체는 인프라 계층에 위치

```java
// domain/repository
public interface UserRepository {
User save(User user);
Optional<User> findById(Long id);
boolean existsByEmail(String email);
}

// infrastructure/persistence
@Repository
public interface JpaUserRepository extends JpaRepository<User, Long>, UserRepository {
boolean existsByEmail(String email);
}
```

🧪 테스트 전략
Fake vs Mock 선택 가이드
✅ Fake 사용 (권장)

빠른 테스트 실행 속도
실제 동작과 유사한 구현
상태 기반 검증
여러 테스트에서 재사용 가능

⚠️ Mock 사용 (제한적)

외부 시스템 연동 (결제 게이트웨이, 메일 서비스 등)
복잡한 Fake 구현이 필요한 경우
행위 검증이 필수적인 경우

Fake 구현 예시
```java
// test/fake/FakeUserRepository.java
public class FakeUserRepository implements UserRepository {
private final Map<Long, User> store = new HashMap<>();
private Long sequence = 1L;

    @Override
    public User save(User user) {
        if (user.getId() == null) {
            User newUser = User.builder()
                .id(sequence++)
                .email(user.getEmail())
                .name(user.getName())
                .build();
            store.put(newUser.getId(), newUser);
            return newUser;
        }
        store.put(user.getId(), user);
        return user;
    }
    
    @Override
    public Optional<User> findById(Long id) {
        return Optional.ofNullable(store.get(id));
    }
    
    @Override
    public boolean existsByEmail(String email) {
        return store.values().stream()
            .anyMatch(user -> user.getEmail().equals(email));
    }
    
    // 테스트 헬퍼 메서드
    public void clear() {
        store.clear();
        sequence = 1L;
    }
    
    public int count() {
        return store.size();
    }
}
```
``` java 
//test/fake/FakePaymentGateway.java
public class FakePaymentGateway implements PaymentGateway {
private boolean shouldSucceed = true;
private final List<PaymentRequest> requestHistory = new ArrayList<>();

    @Override
    public PaymentResult process(PaymentRequest request) {
        requestHistory.add(request);
        
        if (shouldSucceed) {
            return PaymentResult.success(
                "FAKE_TRANSACTION_" + UUID.randomUUID()
            );
        }
        return PaymentResult.failure("결제 실패");
    }
    
    // 테스트 제어 메서드
    public void setFailureMode() {
        this.shouldSucceed = false;
    }
    
    public void setSuccessMode() {
        this.shouldSucceed = true;
    }
    
    public List<PaymentRequest> getRequestHistory() {
        return new ArrayList<>(requestHistory);
    }
    
    public void clear() {
        requestHistory.clear();
        shouldSucceed = true;
    }
}
```
단위 테스트 (Unit Test with Fake)

대상: 도메인 로직, 서비스 메서드
도구: JUnit 5, AssertJ, Fake 구현체
장점: 빠른 실행 속도, 명확한 상태 검증

```java
class OrderServiceTest {
private FakeOrderRepository orderRepository;
private FakePaymentGateway paymentGateway;
private OrderService orderService;

    @BeforeEach
    void setUp() {
        orderRepository = new FakeOrderRepository();
        paymentGateway = new FakePaymentGateway();
        orderService = new OrderService(orderRepository, paymentGateway);
    }
    
    @Test
    @DisplayName("주문 생성 성공")
    void shouldCreateOrderSuccessfully() {
        // given
        OrderRequest request = new OrderRequest(1L, 10000);
        paymentGateway.setSuccessMode();
        
        // when
        Order order = orderService.createOrder(request);
        
        // then
        assertThat(order.getStatus()).isEqualTo(OrderStatus.PAID);
        assertThat(orderRepository.count()).isEqualTo(1);
        assertThat(paymentGateway.getRequestHistory()).hasSize(1);
    }
    
    @Test
    @DisplayName("결제 실패 시 주문 미생성")
    void shouldNotCreateOrderWhenPaymentFails() {
        // given
        OrderRequest request = new OrderRequest(1L, 10000);
        paymentGateway.setFailureMode();
        
        // when & then
        assertThatThrownBy(() -> orderService.createOrder(request))
            .isInstanceOf(PaymentFailedException.class);
        
        assertThat(orderRepository.count()).isEqualTo(0);
    }
    
    @AfterEach
    void tearDown() {
        orderRepository.clear();
        paymentGateway.clear();
    }
}
```
복잡한 시나리오 테스트
```java
class OrderCancellationTest {
private FakeOrderRepository orderRepository;
private FakePaymentGateway paymentGateway;
private FakeRefundService refundService;
private OrderService orderService;

    @BeforeEach
    void setUp() {
        orderRepository = new FakeOrderRepository();
        paymentGateway = new FakePaymentGateway();
        refundService = new FakeRefundService();
        orderService = new OrderService(
            orderRepository, 
            paymentGateway, 
            refundService
        );
    }
    
    @Test
    @DisplayName("주문 취소 시 환불 처리")
    void shouldRefundWhenOrderCancelled() {
        // given
        Order order = orderRepository.save(
            Order.create(1L, Money.of(10000), OrderStatus.PAID)
        );
        
        // when
        orderService.cancelOrder(order.getId());
        
        // then
        Order cancelledOrder = orderRepository.findById(order.getId()).get();
        assertThat(cancelledOrder.getStatus()).isEqualTo(OrderStatus.CANCELLED);
        assertThat(refundService.getRefundHistory()).hasSize(1);
        assertThat(refundService.getRefundHistory().get(0).getAmount())
            .isEqualTo(Money.of(10000));
    }
}
```
통합 테스트 (Integration Test)

대상: API 엔드포인트, 전체 플로우
도구: @SpringBootTest, MockMvc, H2
데이터: H2 인메모리 DB 사용

```java
@SpringBootTest
@AutoConfigureMockMvc
class OrderControllerTest {
@Autowired
private MockMvc mockMvc;

    @Autowired
    private OrderRepository orderRepository;
    
    @Test
    void shouldReturnOrderDetails() throws Exception {
        // given
        Order order = orderRepository.save(
            Order.create(1L, Money.of(10000), OrderStatus.PAID)
        );
        
        // when & then
        mockMvc.perform(get("/api/orders/" + order.getId()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(order.getId()))
            .andExpect(jsonPath("$.status").value("PAID"));
    }
}
```
🎨 Fake 구현 모범 사례
1. 간단하고 명확하게
   ```java
   public class FakeEmailService implements EmailService {
   private final List<Email> sentEmails = new ArrayList<>();

   @Override
   public void send(Email email) {
   sentEmails.add(email);
   }

   public List<Email> getSentEmails() {
   return new ArrayList<>(sentEmails);
   }

   public void clear() {
   sentEmails.clear();
   }
   }
   ```
2. 실제 구현과 동일한 인터페이스
```java
   // 인터페이스
   public interface ProductRepository {
   Product save(Product product);
   Optional<Product> findById(Long id);
   List<Product> findByCategory(Category category);
   }
   

// Fake 구현
    public class FakeProductRepository implements ProductRepository {
    private final Map<Long, Product> store = new HashMap<>();
    private Long sequence = 1L;

    @Override
    public Product save(Product product) {
        // 실제와 유사한 동작
    }
    
    @Override
    public Optional<Product> findById(Long id) {
        return Optional.ofNullable(store.get(id));
    }
    
    @Override
    public List<Product> findByCategory(Category category) {
        return store.values().stream()
            .filter(p -> p.getCategory().equals(category))
            .collect(Collectors.toList());
    }
}
```
3. 테스트 헬퍼 메서드 제공
   ```java
   public class FakeInventoryService implements InventoryService {
   private final Map<Long, Integer> stock = new HashMap<>();

   @Override
   public boolean isAvailable(Long productId, int quantity) {
   return stock.getOrDefault(productId, 0) >= quantity;
   }

   @Override
   public void decrease(Long productId, int quantity) {
   int current = stock.getOrDefault(productId, 0);
   stock.put(productId, current - quantity);
   }

   // 테스트 헬퍼
   public void setStock(Long productId, int quantity) {
   stock.put(productId, quantity);
   }

   public int getStock(Long productId) {
   return stock.getOrDefault(productId, 0);
   }

   public void clear() {
   stock.clear();
   }
   }
   ```

⚙️ 설정 예시
application.yml
```yml
spring:
  application:
    name: my-project

  datasource:
    url: jdbc:h2:mem:testdb
    driver-class-name: org.h2.Driver
    username: sa
    password:

  h2:
    console:
      enabled: true
      path: /h2-console

  jpa:
    hibernate:
      ddl-auto: create-drop
    show-sql: true
    properties:
      hibernate:
        format_sql: true
        use_sql_comments: true

logging:
  level:
    org.hibernate.SQL: DEBUG
    org.hibernate.type.descriptor.sql.BasicBinder: TRACE
```
build.gradle
```gradle

plugins {
    id 'java'
    id 'org.springframework.boot' version '3.5.6'
    id 'io.spring.dependency-management' version '1.1.4'
    id 'jacoco'
}

group = 'com.example'
version = '0.0.1-SNAPSHOT'
sourceCompatibility = '17'

configurations {
    compileOnly {
        extendsFrom annotationProcessor
    }
}

repositories {
    mavenCentral()
}

dependencies {
    implementation 'org.springframework.boot:spring-boot-starter-web'
    implementation 'org.springframework.boot:spring-boot-starter-data-jpa'
    compileOnly 'org.projectlombok:lombok'
    annotationProcessor 'org.projectlombok:lombok'
    runtimeOnly 'com.h2database:h2'
    
    testImplementation 'org.springframework.boot:spring-boot-starter-test'
    testImplementation 'org.assertj:assertj-core'
}

tasks.named('test') {
    useJUnitPlatform()
    finalizedBy jacocoTestReport
}

jacocoTestReport {
    dependsOn test
    reports {
        xml.required = true
        html.required = true
    }
}
```

📌 체크리스트
프로젝트 진행 시 다음 항목들을 확인하세요:

새 패키지 추가 시 기존 패키지와 충돌 여부 확인
테스트 커버리지 90% 이상 유지
TDD 사이클(Red → Green → Refactor) 준수
기능 요구사항을 테스트로 먼저 작성
도메인 로직은 엔티티/값 객체에 위치
중요 로직은 인터페이스로 추상화
계층 간 의존성 방향 준수
단위 테스트에는 Fake 사용 (Mock 최소화)
Fake 구현체는 test/fake 패키지에 위치
코드 리뷰 전 테스트 전체 실행 및 통과 확인