# 🛠️ IPO Notifier - Developer Guide
## Built by Basuki (bsknath@gmail.com)

---

## 🎯 **For Developers Building On This Project**

This guide provides everything you need to understand, extend, and build upon the IPO Notifier platform.

---

## 🏗️ **Project Architecture Overview**

### **Core Components**
```
src/main/java/com/ipodigest/notifier/
├── controller/          # REST API endpoints
├── service/            # Business logic layer
├── model/              # JPA entities
├── repository/         # Data access layer
├── dto/                # Data transfer objects
├── config/             # Configuration classes
└── exception/          # Custom exceptions
```

### **Key Services & Their Purpose**

| Service | Purpose | Key Methods |
|---------|---------|-------------|
| **IpoIngestionService** | Fetch IPO data from external APIs | `fetchFromPrimarySource()`, `refreshIpoData()` |
| **EmailService** | Handle email notifications | `sendDigestEmail()`, `sendVerificationEmail()` |
| **SubscriberService** | Manage user subscriptions | `subscribe()`, `verify()`, `unsubscribe()` |
| **AnalyticsService** | Track metrics and analytics | `getSubscriberStats()`, `trackUserEvent()` |
| **PredictionService** | AI-powered predictions | `predictIpoSuccess()`, `analyzeMarketTrends()` |
| **NotificationService** | Multi-channel notifications | `sendNotification()`, `updatePreferences()` |
| **WebSocketService** | Real-time updates | `broadcastIpoUpdate()`, `sendPersonalizedUpdate()` |
| **MetricsService** | Custom metrics collection | `incrementEmailsSent()`, `updateActiveSubscribers()` |
| **SentimentAnalysisService** | AI sentiment analysis | `analyzeSentiment()`, `analyzeMarketSentiment()` |
| **PaymentService** | Payment processing | `createPayment()`, `verifyPayment()` |

---

## 📊 **Database Schema**

### **Core Tables**
```sql
-- Subscribers
CREATE TABLE subscribers (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    email VARCHAR(255) UNIQUE NOT NULL,
    verified BOOLEAN DEFAULT FALSE,
    verification_token VARCHAR(255),
    unsubscribe_token VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- IPO Events
CREATE TABLE ipo_events (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    company_name VARCHAR(255) NOT NULL,
    symbol VARCHAR(50),
    open_date DATE,
    close_date DATE,
    listing_date DATE,
    price_band VARCHAR(100),
    lot_size INTEGER,
    issue_size VARCHAR(100),
    issue_type VARCHAR(50),
    status VARCHAR(50),
    fingerprint VARCHAR(255) UNIQUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Notification Preferences
CREATE TABLE notification_preferences (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    subscriber_id BIGINT,
    channel_type VARCHAR(50),
    enabled BOOLEAN DEFAULT TRUE,
    webhook_url VARCHAR(500),
    telegram_chat_id VARCHAR(100),
    FOREIGN KEY (subscriber_id) REFERENCES subscribers(id)
);

-- Analytics Events
CREATE TABLE analytics_events (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    event_type VARCHAR(100),
    user_id BIGINT,
    event_data TEXT,
    session_id VARCHAR(100),
    ip_address VARCHAR(45),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

---

## 🔌 **API Endpoints Reference**

### **Analytics APIs**
```java
// Get subscriber statistics
GET /api/analytics/subscribers/stats
Response: SubscriberStats { totalSubscribers, activeSubscribers, growthRate }

// Track user events
POST /api/analytics/events/track
Body: { eventType, userId, eventData, sessionId }

// Get IPO performance data
GET /api/analytics/ipos/performance?period=30d
Response: IpoPerformanceData { performanceMetrics, trends }
```

### **AI Prediction APIs**
```java
// Predict IPO success
GET /api/predictions/ipo-success?symbol=TECHIN
Response: IpoSuccessPrediction { successProbability, riskScore, recommendation }

// Get market trends
GET /api/predictions/market-trends?sector=TECHNOLOGY
Response: MarketTrendAnalysis { trends, predictions, confidence }
```

### **Real-time WebSocket**
```javascript
// Connect to WebSocket
const socket = new SockJS('/ws');
const stompClient = Stomp.over(socket);

// Subscribe to IPO updates
stompClient.subscribe('/topic/ipo-updates', (message) => {
    const update = JSON.parse(message.body);
    // Handle real-time IPO updates
});

// Subscribe to personal notifications
stompClient.subscribe('/queue/personal', (message) => {
    const notification = JSON.parse(message.body);
    // Handle personalized notifications
});
```

---

## 🔧 **Extending the Platform**

### **Adding New Notification Channels**

#### **1. Create Notification Channel Enum**
```java
public enum NotificationChannel {
    EMAIL, SMS, TELEGRAM, SLACK, DISCORD, WHATSAPP, 
    PUSH_NOTIFICATION // New channel
}
```

#### **2. Implement Channel Service**
```java
@Service
public class PushNotificationService {
    
    public void sendPushNotification(String userId, String message) {
        // Implement push notification logic
        // Use Firebase, OneSignal, or similar service
    }
}
```

#### **3. Update NotificationService**
```java
@Service
public class NotificationService {
    
    private final PushNotificationService pushNotificationService;
    
    public void sendNotification(NotificationRequest request) {
        switch (request.getChannel()) {
            case PUSH_NOTIFICATION:
                pushNotificationService.sendPushNotification(
                    request.getUserId(), request.getMessage());
                break;
            // ... other channels
        }
    }
}
```

### **Adding New Analytics Metrics**

#### **1. Create Custom Metric**
```java
@Service
public class CustomMetricsService {
    
    private final Counter customEventCounter;
    
    public CustomMetricsService(MeterRegistry meterRegistry) {
        this.customEventCounter = Counter.builder("custom_events_total")
                .description("Total custom events")
                .register(meterRegistry);
    }
    
    public void incrementCustomEvent(String eventType) {
        customEventCounter.increment("type", eventType);
    }
}
```

#### **2. Add Analytics Endpoint**
```java
@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {
    
    @GetMapping("/custom/metrics")
    public ResponseEntity<CustomMetrics> getCustomMetrics() {
        // Return custom analytics data
        return ResponseEntity.ok(analyticsService.getCustomMetrics());
    }
}
```

### **Adding New AI/ML Features**

#### **1. Create Prediction Model**
```java
@Service
public class CustomPredictionService {
    
    public PredictionResult predictCustomMetric(String inputData) {
        // Implement your ML model
        // Can integrate with Python ML services via REST API
        
        return PredictionResult.builder()
                .prediction(calculatedValue)
                .confidence(confidenceScore)
                .factors(influencingFactors)
                .build();
    }
}
```

#### **2. Add Prediction Endpoint**
```java
@RestController
@RequestMapping("/api/predictions")
public class PredictionController {
    
    @GetMapping("/custom-prediction")
    public ResponseEntity<PredictionResult> getCustomPrediction(
            @RequestParam String inputData) {
        return ResponseEntity.ok(
            customPredictionService.predictCustomMetric(inputData));
    }
}
```

---

## 🔄 **Integration Patterns**

### **External API Integration**
```java
@Service
public class ExternalApiService {
    
    private final RestTemplate restTemplate;
    private final CircuitBreaker circuitBreaker;
    
    @Retryable(value = {Exception.class}, maxAttempts = 3)
    public ApiResponse callExternalApi(String endpoint) {
        return circuitBreaker.executeSupplier(() -> {
            return restTemplate.getForObject(endpoint, ApiResponse.class);
        });
    }
    
    @Recover
    public ApiResponse recover(Exception ex, String endpoint) {
        // Fallback logic when external API fails
        return ApiResponse.fallback();
    }
}
```

### **Event-Driven Architecture**
```java
@Component
public class IpoEventPublisher {
    
    private final ApplicationEventPublisher eventPublisher;
    
    public void publishIpoUpdate(IpoEvent ipoEvent) {
        IpoUpdateEvent event = new IpoUpdateEvent(this, ipoEvent);
        eventPublisher.publishEvent(event);
    }
}

@EventListener
@Async
public void handleIpoUpdate(IpoUpdateEvent event) {
    // Handle IPO update asynchronously
    webSocketService.broadcastIpoUpdate(event.getIpoEvent());
    notificationService.sendIpoNotifications(event.getIpoEvent());
}
```

### **Caching Strategy**
```java
@Service
public class CachedDataService {
    
    @Cacheable(value = "ipoData", key = "#dateRange")
    public List<IpoEvent> getIpoData(String dateRange) {
        // Expensive operation - results cached
        return ipoRepository.findByDateRange(dateRange);
    }
    
    @CacheEvict(value = "ipoData", allEntries = true)
    public void refreshCache() {
        // Clear cache when data is updated
    }
}
```

---

## 🧪 **Testing Patterns**

### **Unit Testing**
```java
@ExtendWith(MockitoExtension.class)
class SubscriberServiceTest {
    
    @Mock
    private SubscriberRepository subscriberRepository;
    
    @Mock
    private EmailService emailService;
    
    @InjectMocks
    private SubscriberService subscriberService;
    
    @Test
    void shouldCreateSubscriberSuccessfully() {
        // Given
        SubscriberDto request = SubscriberDto.builder()
                .email("test@example.com")
                .build();
        
        // When
        SubscriberDto result = subscriberService.subscribe(request);
        
        // Then
        assertThat(result.getEmail()).isEqualTo("test@example.com");
        verify(emailService).sendVerificationEmail(any());
    }
}
```

### **Integration Testing**
```java
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
class IpoControllerIntegrationTest {
    
    @Container
    static MySQLContainer<?> mysql = new MySQLContainer<>("mysql:8.0")
            .withDatabaseName("test_db")
            .withUsername("test")
            .withPassword("test");
    
    @Autowired
    private TestRestTemplate restTemplate;
    
    @Test
    void shouldReturnIpoData() {
        // Given
        String url = "/api/ipos";
        
        // When
        ResponseEntity<List> response = restTemplate.getForEntity(url, List.class);
        
        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
    }
}
```

---

## 📦 **Deployment & DevOps**

### **Docker Configuration**
```dockerfile
# Multi-stage build for optimization
FROM openjdk:21-jdk-slim as builder
WORKDIR /app
COPY . .
RUN ./mvnw clean package -DskipTests

FROM openjdk:21-jre-slim
WORKDIR /app
COPY --from=builder /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

### **CI/CD Pipeline (GitHub Actions)**
```yaml
name: CI/CD Pipeline
on:
  push:
    branches: [main]
  pull_request:
    branches: [main]

jobs:
  test:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v3
      - uses: actions/setup-java@v3
        with:
          java-version: '21'
      - run: ./mvnw test
      - run: ./mvnw jacoco:report
      
  build-and-deploy:
    needs: test
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v3
      - run: docker build -t ipo-notifier .
      - run: docker push ${{ secrets.DOCKER_REGISTRY }}/ipo-notifier
```

---

## 🔐 **Security Implementation**

### **JWT Authentication**
```java
@Component
public class JwtTokenProvider {
    
    private final String jwtSecret;
    private final int jwtExpirationMs;
    
    public String generateToken(UserPrincipal userPrincipal) {
        Date expiryDate = new Date(System.currentTimeMillis() + jwtExpirationMs);
        
        return Jwts.builder()
                .setSubject(userPrincipal.getEmail())
                .setIssuedAt(new Date())
                .setExpiration(expiryDate)
                .signWith(SignatureAlgorithm.HS512, jwtSecret)
                .compact();
    }
    
    public boolean validateToken(String authToken) {
        try {
            Jwts.parser().setSigningKey(jwtSecret).parseClaimsJws(authToken);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }
}
```

### **Input Validation**
```java
@RestController
@Validated
public class SubscriberController {
    
    @PostMapping("/api/subscribers")
    public ResponseEntity<SubscriberDto> subscribe(
            @Valid @RequestBody SubscriberDto request) {
        // Validation handled by @Valid annotation
        return ResponseEntity.ok(subscriberService.subscribe(request));
    }
}

@Data
public class SubscriberDto {
    
    @NotBlank(message = "Email is required")
    @Email(message = "Email should be valid")
    private String email;
    
    @Size(max = 100, message = "Name should not exceed 100 characters")
    private String name;
}
```

---

## 📊 **Monitoring & Observability**

### **Custom Metrics**
```java
@Component
public class BusinessMetrics {
    
    private final Counter subscriptionCounter;
    private final Timer emailProcessingTimer;
    private final Gauge activeSubscribersGauge;
    
    public BusinessMetrics(MeterRegistry meterRegistry) {
        this.subscriptionCounter = Counter.builder("subscriptions_total")
                .description("Total subscriptions created")
                .register(meterRegistry);
                
        this.emailProcessingTimer = Timer.builder("email_processing_duration")
                .description("Email processing time")
                .register(meterRegistry);
                
        this.activeSubscribersGauge = Gauge.builder("active_subscribers")
                .description("Number of active subscribers")
                .register(meterRegistry, this, BusinessMetrics::getActiveSubscriberCount);
    }
    
    public void incrementSubscriptions() {
        subscriptionCounter.increment();
    }
    
    public Timer.Sample startEmailTimer() {
        return Timer.start(meterRegistry);
    }
    
    private double getActiveSubscriberCount() {
        // Return current active subscriber count
        return subscriberRepository.countByVerifiedTrue();
    }
}
```

### **Health Checks**
```java
@Component
public class CustomHealthIndicator implements HealthIndicator {
    
    private final ExternalApiService externalApiService;
    
    @Override
    public Health health() {
        try {
            externalApiService.checkApiHealth();
            return Health.up()
                    .withDetail("external-api", "Available")
                    .build();
        } catch (Exception e) {
            return Health.down()
                    .withDetail("external-api", "Unavailable")
                    .withException(e)
                    .build();
        }
    }
}
```

---

## 🚀 **Performance Optimization**

### **Database Optimization**
```java
@Entity
@Table(name = "ipo_events", indexes = {
    @Index(name = "idx_company_name", columnList = "company_name"),
    @Index(name = "idx_open_date", columnList = "open_date"),
    @Index(name = "idx_status", columnList = "status")
})
public class IpoEvent {
    // Entity definition with optimized indexes
}

@Repository
public interface IpoEventRepository extends JpaRepository<IpoEvent, Long> {
    
    @Query("SELECT i FROM IpoEvent i WHERE i.openDate BETWEEN :startDate AND :endDate")
    List<IpoEvent> findByDateRange(@Param("startDate") LocalDate startDate, 
                                   @Param("endDate") LocalDate endDate);
    
    @Query(value = "SELECT * FROM ipo_events WHERE status = :status LIMIT :limit", 
           nativeQuery = true)
    List<IpoEvent> findByStatusWithLimit(@Param("status") String status, 
                                         @Param("limit") int limit);
}
```

### **Async Processing**
```java
@Configuration
@EnableAsync
public class AsyncConfig {
    
    @Bean(name = "taskExecutor")
    public TaskExecutor taskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(10);
        executor.setMaxPoolSize(20);
        executor.setQueueCapacity(100);
        executor.setThreadNamePrefix("async-");
        executor.initialize();
        return executor;
    }
}

@Service
public class AsyncNotificationService {
    
    @Async("taskExecutor")
    public CompletableFuture<Void> sendNotificationsAsync(List<Subscriber> subscribers) {
        // Process notifications asynchronously
        subscribers.parallelStream().forEach(this::sendNotification);
        return CompletableFuture.completedFuture(null);
    }
}
```

---

## 📚 **Development Resources**

### **Key Configuration Files**
- `application.properties` - Main configuration
- `application-basuki.properties` - Developer-specific config
- `.env.example` - Environment template
- `docker-compose.prod.yml` - Production deployment
- `pom.xml` - Maven dependencies

### **Documentation Files**
- `README.md` - Project overview
- `QUICK_START.md` - Setup guide
- `TECHNOLOGY_DECISIONS.md` - Architecture decisions
- `SWAGGER_API_DOCUMENTATION.md` - API documentation
- `MONITORING_SETUP.md` - Monitoring guide

### **Testing Resources**
- `postman/` - API testing collection
- `src/test/` - Unit and integration tests
- `BasukiTestSuite.java` - Comprehensive test suite

---

## 🎯 **Next Steps for Developers**

### **Immediate Extensions**
1. **Frontend Development** - Build React/Vue.js dashboard
2. **Mobile Apps** - Create iOS/Android applications
3. **Additional APIs** - Extend analytics and prediction endpoints
4. **New Integrations** - Add more data sources and notification channels

### **Advanced Features**
1. **Machine Learning** - Implement advanced prediction models
2. **Microservices** - Decompose into smaller services
3. **Event Streaming** - Add Kafka for event processing
4. **Multi-tenancy** - Support multiple organizations

### **Infrastructure**
1. **Kubernetes** - Container orchestration
2. **Service Mesh** - Istio for microservices communication
3. **Distributed Tracing** - Jaeger/Zipkin integration
4. **Log Aggregation** - ELK stack implementation

---

<div align="center">

## 🛠️ **Ready for Development**

**This codebase provides a solid foundation for building enterprise-grade applications**

🌟 **Built by Basuki** | 📧 bsknath@gmail.com | 🔗 [GitHub](https://github.com/basukinath)

*Comprehensive developer guide for extending the IPO Notifier platform*

</div>