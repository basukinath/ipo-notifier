# 🏗️ IPO Notifier - Architecture Overview
## Built by Basuki (bsknath@gmail.com)

---

## 🎯 **System Architecture**

```mermaid
graph TB
    subgraph "Client Layer"
        A[Web Dashboard]
        B[Mobile App]
        C[API Clients]
        D[Postman/Swagger]
    end
    
    subgraph "Load Balancer"
        E[Nginx]
        F[SSL Termination]
        G[Rate Limiting]
    end
    
    subgraph "Application Layer"
        H[Spring Boot App]
        I[WebSocket Server]
        J[Async Processors]
    end
    
    subgraph "Business Services"
        K[IPO Service]
        L[Analytics Service]
        M[Prediction Service]
        N[Notification Service]
        O[Subscriber Service]
    end
    
    subgraph "Data Layer"
        P[MySQL Database]
        Q[Redis Cache]
        R[File Storage]
    end
    
    subgraph "External APIs"
        S[Finnhub API]
        T[Email Service]
        U[SMS/WhatsApp]
        V[Telegram Bot]
    end
    
    subgraph "Monitoring"
        W[Prometheus]
        X[Grafana]
        Y[Alertmanager]
    end
    
    A --> E
    B --> E
    C --> E
    D --> E
    E --> H
    H --> K
    H --> L
    H --> M
    H --> N
    H --> O
    K --> P
    L --> P
    M --> P
    N --> T
    N --> U
    N --> V
    O --> P
    H --> Q
    K --> S
    H --> W
    W --> X
    W --> Y
```

---

## 📦 **Component Architecture**

### **1. Presentation Layer**
```
Controllers/
├── AnalyticsController      # Analytics & metrics endpoints
├── PredictionController     # AI prediction endpoints
├── SubscriberController     # User management
├── IpoController           # IPO data endpoints
├── NotificationController   # Notification management
├── AdminController         # Administrative operations
└── WebSocketController     # Real-time communication
```

### **2. Business Logic Layer**
```
Services/
├── IpoIngestionService     # External data fetching
├── AnalyticsService        # Metrics & tracking
├── PredictionService       # AI/ML predictions
├── EmailService           # Email notifications
├── NotificationService    # Multi-channel notifications
├── SubscriberService      # User management
├── WebSocketService       # Real-time updates
├── MetricsService         # Custom metrics
├── SentimentAnalysisService # AI sentiment analysis
└── PaymentService         # Payment processing
```

### **3. Data Access Layer**
```
Repositories/
├── SubscriberRepository
├── IpoEventRepository
├── NotificationPreferenceRepository
├── DigestRunRepository
├── AnalyticsEventRepository
└── Custom Query Methods
```

### **4. Configuration Layer**
```
Config/
├── DatabaseConfig         # JPA & Hibernate setup
├── SecurityConfig         # JWT & CORS configuration
├── CacheConfig           # Redis caching setup
├── AsyncConfig           # Async processing
├── WebSocketConfig       # Real-time communication
├── OpenApiConfig         # API documentation
├── MetricsConfig         # Prometheus metrics
└── MDCConfig             # Structured logging
```

---

## 🔄 **Data Flow Architecture**

### **IPO Data Ingestion Flow**
```mermaid
sequenceDiagram
    participant Scheduler
    participant IpoService
    participant FinnhubAPI
    participant Database
    participant Cache
    participant WebSocket
    participant Subscribers
    
    Scheduler->>IpoService: Trigger data refresh
    IpoService->>FinnhubAPI: Fetch IPO data
    FinnhubAPI-->>IpoService: Return IPO data
    IpoService->>Database: Store/Update IPOs
    IpoService->>Cache: Update cache
    IpoService->>WebSocket: Broadcast updates
    WebSocket->>Subscribers: Real-time notifications
```

### **User Subscription Flow**
```mermaid
sequenceDiagram
    participant User
    participant API
    participant SubscriberService
    participant Database
    participant EmailService
    participant Analytics
    
    User->>API: POST /api/subscribers
    API->>SubscriberService: Create subscription
    SubscriberService->>Database: Save subscriber
    SubscriberService->>EmailService: Send verification
    EmailService-->>User: Verification email
    User->>API: GET /verify?token=xxx
    API->>SubscriberService: Verify email
    SubscriberService->>Database: Update verified status
    SubscriberService->>Analytics: Track event
```

### **Notification Processing Flow**
```mermaid
sequenceDiagram
    participant Scheduler
    participant NotificationService
    participant Database
    participant EmailService
    participant SMSService
    participant TelegramService
    participant Analytics
    
    Scheduler->>NotificationService: Trigger notifications
    NotificationService->>Database: Get subscribers
    par Email Notifications
        NotificationService->>EmailService: Send emails
    and SMS Notifications
        NotificationService->>SMSService: Send SMS
    and Telegram Notifications
        NotificationService->>TelegramService: Send messages
    end
    NotificationService->>Analytics: Track delivery metrics
```

---

## 🗄️ **Database Design**

### **Core Tables**
```sql
-- Subscribers table
CREATE TABLE subscribers (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    email VARCHAR(255) UNIQUE NOT NULL,
    name VARCHAR(255),
    verified BOOLEAN DEFAULT FALSE,
    verification_token VARCHAR(255),
    unsubscribe_token VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    INDEX idx_email (email),
    INDEX idx_verified (verified),
    INDEX idx_verification_token (verification_token),
    INDEX idx_unsubscribe_token (unsubscribe_token)
);

-- IPO Events table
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
    sector VARCHAR(100),
    lead_manager VARCHAR(255),
    fingerprint VARCHAR(255) UNIQUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    INDEX idx_company_name (company_name),
    INDEX idx_symbol (symbol),
    INDEX idx_open_date (open_date),
    INDEX idx_status (status),
    INDEX idx_sector (sector),
    INDEX idx_fingerprint (fingerprint)
);

-- Notification Preferences table
CREATE TABLE notification_preferences (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    subscriber_id BIGINT NOT NULL,
    channel_type VARCHAR(50) NOT NULL,
    enabled BOOLEAN DEFAULT TRUE,
    webhook_url VARCHAR(500),
    telegram_chat_id VARCHAR(100),
    phone_number VARCHAR(20),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    FOREIGN KEY (subscriber_id) REFERENCES subscribers(id) ON DELETE CASCADE,
    INDEX idx_subscriber_channel (subscriber_id, channel_type),
    INDEX idx_enabled (enabled)
);

-- Analytics Events table
CREATE TABLE analytics_events (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    event_type VARCHAR(100) NOT NULL,
    user_id BIGINT,
    event_data TEXT,
    session_id VARCHAR(100),
    ip_address VARCHAR(45),
    user_agent TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    INDEX idx_event_type (event_type),
    INDEX idx_user_id (user_id),
    INDEX idx_session_id (session_id),
    INDEX idx_created_at (created_at)
);

-- Digest Runs table
CREATE TABLE digest_runs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    run_id VARCHAR(100) UNIQUE NOT NULL,
    status VARCHAR(50) NOT NULL,
    total_subscribers INTEGER,
    emails_sent INTEGER DEFAULT 0,
    emails_failed INTEGER DEFAULT 0,
    started_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    completed_at TIMESTAMP NULL,
    error_message TEXT,
    
    INDEX idx_run_id (run_id),
    INDEX idx_status (status),
    INDEX idx_started_at (started_at)
);
```

### **Database Relationships**
```mermaid
erDiagram
    SUBSCRIBERS ||--o{ NOTIFICATION_PREFERENCES : has
    SUBSCRIBERS ||--o{ IPO_SUBSCRIPTIONS : creates
    IPO_EVENTS ||--o{ IPO_SUBSCRIPTIONS : referenced_by
    SUBSCRIBERS ||--o{ ANALYTICS_EVENTS : generates
    DIGEST_RUNS ||--o{ DIGEST_EMAILS : contains
    
    SUBSCRIBERS {
        bigint id PK
        string email UK
        string name
        boolean verified
        string verification_token
        string unsubscribe_token
        timestamp created_at
    }
    
    IPO_EVENTS {
        bigint id PK
        string company_name
        string symbol
        date open_date
        date close_date
        string status
        string fingerprint UK
    }
    
    NOTIFICATION_PREFERENCES {
        bigint id PK
        bigint subscriber_id FK
        string channel_type
        boolean enabled
        string webhook_url
        string telegram_chat_id
    }
    
    ANALYTICS_EVENTS {
        bigint id PK
        string event_type
        bigint user_id
        text event_data
        string session_id
        timestamp created_at
    }
```

---

## 🔧 **Technology Stack Details**

### **Backend Technologies**
| Component | Technology | Version | Purpose |
|-----------|------------|---------|---------|
| **Runtime** | Java | 21 LTS | Application runtime |
| **Framework** | Spring Boot | 3.2.x | Web framework |
| **Security** | Spring Security | 6.x | Authentication & authorization |
| **Data Access** | Spring Data JPA | 3.x | Database abstraction |
| **Database** | MySQL | 8.0 | Primary data store |
| **Caching** | Redis | 7.x | Application caching |
| **Build Tool** | Maven | 3.9.x | Dependency management |
| **Testing** | JUnit 5 | 5.10.x | Unit testing |
| **API Docs** | SpringDoc OpenAPI | 2.2.x | API documentation |

### **Infrastructure Technologies**
| Component | Technology | Version | Purpose |
|-----------|------------|---------|---------|
| **Containerization** | Docker | 24.x | Application packaging |
| **Orchestration** | Docker Compose | 2.x | Multi-container management |
| **Reverse Proxy** | Nginx | 1.25.x | Load balancing & SSL |
| **Monitoring** | Prometheus | 2.47.x | Metrics collection |
| **Visualization** | Grafana | 10.x | Monitoring dashboards |
| **Alerting** | Alertmanager | 0.26.x | Alert management |

### **External Integrations**
| Service | Purpose | API Version |
|---------|---------|-------------|
| **Finnhub** | IPO data source | v1 |
| **Gmail SMTP** | Email delivery | SMTP |
| **Twilio** | SMS & WhatsApp | v1 |
| **Telegram Bot API** | Telegram notifications | Bot API 6.0 |
| **Razorpay** | Payment processing | v1 |

---

## 🔐 **Security Architecture**

### **Authentication & Authorization**
```mermaid
graph LR
    A[Client Request] --> B[JWT Filter]
    B --> C{Valid Token?}
    C -->|Yes| D[Extract Claims]
    C -->|No| E[Return 401]
    D --> F[Set Security Context]
    F --> G[Controller Method]
    G --> H[Method Security]
    H --> I[Business Logic]
```

### **Security Layers**
1. **Network Security**
   - HTTPS/TLS encryption
   - CORS configuration
   - Rate limiting
   - IP whitelisting (admin endpoints)

2. **Application Security**
   - JWT token authentication
   - Input validation & sanitization
   - SQL injection prevention
   - XSS protection

3. **Data Security**
   - Password hashing (BCrypt)
   - Sensitive data encryption
   - Audit logging
   - Data masking in logs

### **Security Configuration**
```java
@Configuration
@EnableWebSecurity
public class SecurityConfig {
    
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        return http
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session -> session.sessionCreationPolicy(STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/public/**").permitAll()
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .anyRequest().authenticated()
            )
            .oauth2ResourceServer(oauth2 -> oauth2.jwt(withDefaults()))
            .build();
    }
}
```

---

## 📊 **Monitoring Architecture**

### **Metrics Collection**
```mermaid
graph TD
    A[Application] --> B[Micrometer]
    B --> C[Prometheus]
    C --> D[Grafana]
    C --> E[Alertmanager]
    E --> F[Email/Slack Alerts]
    
    G[Custom Metrics] --> B
    H[JVM Metrics] --> B
    I[HTTP Metrics] --> B
    J[Database Metrics] --> B
```

### **Key Metrics Tracked**
```java
// Business Metrics
ipo_notifier_emails_sent_total
ipo_notifier_active_subscribers
ipo_notifier_ipo_predictions_generated
ipo_notifier_revenue_total

// Technical Metrics
http_server_requests_duration_seconds
jvm_memory_used_bytes
database_connections_active
cache_hit_ratio

// Custom Metrics
subscriber_growth_rate
email_delivery_success_rate
api_response_time_p95
notification_channel_usage
```

### **Alerting Rules**
```yaml
groups:
  - name: ipo-notifier-alerts
    rules:
      - alert: HighErrorRate
        expr: rate(http_server_requests_total{status=~"5.."}[5m]) > 0.1
        for: 5m
        labels:
          severity: critical
        annotations:
          summary: "High error rate detected"
          
      - alert: DatabaseConnectionIssue
        expr: database_connections_active / database_connections_max > 0.8
        for: 2m
        labels:
          severity: warning
        annotations:
          summary: "Database connection pool nearly exhausted"
```

---

## 🔄 **Scalability Architecture**

### **Horizontal Scaling Strategy**
```mermaid
graph TB
    subgraph "Load Balancer"
        A[Nginx]
    end
    
    subgraph "Application Instances"
        B[App Instance 1]
        C[App Instance 2]
        D[App Instance N]
    end
    
    subgraph "Shared Services"
        E[MySQL Master]
        F[MySQL Replica]
        G[Redis Cluster]
    end
    
    A --> B
    A --> C
    A --> D
    B --> E
    C --> E
    D --> E
    B --> F
    C --> F
    D --> F
    B --> G
    C --> G
    D --> G
```

### **Performance Optimizations**
1. **Database Optimizations**
   - Connection pooling (HikariCP)
   - Query optimization with indexes
   - Read replicas for analytics
   - Partitioning for large tables

2. **Caching Strategy**
   - Application-level caching
   - Redis distributed cache
   - HTTP response caching
   - Database query result caching

3. **Async Processing**
   - Email sending via async threads
   - Background data processing
   - Event-driven architecture
   - Message queues for high volume

### **Scaling Metrics**
| Metric | Current Capacity | Scale Trigger |
|--------|------------------|---------------|
| **Concurrent Users** | 1,000 | >800 users |
| **API Requests/sec** | 500 | >400 req/sec |
| **Database Connections** | 20 | >16 connections |
| **Memory Usage** | 2GB | >1.6GB usage |
| **Email Queue** | 10,000 | >8,000 queued |

---

## 🚀 **Deployment Architecture**

### **Container Architecture**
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
HEALTHCHECK --interval=30s --timeout=10s --start-period=60s --retries=3 \
  CMD curl -f http://localhost:8080/actuator/health || exit 1
ENTRYPOINT ["java", "-jar", "app.jar"]
```

### **Environment Configuration**
```yaml
# docker-compose.prod.yml
version: '3.8'
services:
  app:
    build: .
    ports:
      - "8080:8080"
    environment:
      - SPRING_PROFILES_ACTIVE=prod
      - JAVA_OPTS=-Xmx2g -Xms1g -XX:+UseG1GC
    depends_on:
      - mysql
      - redis
    healthcheck:
      test: ["CMD", "curl", "-f", "http://localhost:8080/actuator/health"]
      interval: 30s
      timeout: 10s
      retries: 3
```

### **CI/CD Pipeline**
```yaml
# .github/workflows/ci-cd.yml
name: CI/CD Pipeline
on:
  push:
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
      - run: docker push ${{ secrets.REGISTRY }}/ipo-notifier
      - run: kubectl apply -f k8s/
```

---

## 📈 **Future Architecture Evolution**

### **Microservices Decomposition**
```mermaid
graph TB
    subgraph "API Gateway"
        A[Kong/Zuul]
    end
    
    subgraph "Core Services"
        B[User Service]
        C[IPO Service]
        D[Notification Service]
        E[Analytics Service]
        F[Prediction Service]
    end
    
    subgraph "Data Services"
        G[User DB]
        H[IPO DB]
        I[Analytics DB]
        J[Cache Layer]
    end
    
    subgraph "Message Bus"
        K[Apache Kafka]
    end
    
    A --> B
    A --> C
    A --> D
    A --> E
    A --> F
    B --> G
    C --> H
    E --> I
    B --> K
    C --> K
    D --> K
    E --> K
```

### **Cloud-Native Evolution**
1. **Kubernetes Deployment**
   - Container orchestration
   - Auto-scaling
   - Service mesh (Istio)
   - Ingress controllers

2. **Event Streaming**
   - Apache Kafka for events
   - Event sourcing patterns
   - CQRS implementation
   - Saga patterns

3. **Observability**
   - Distributed tracing (Jaeger)
   - Log aggregation (ELK)
   - APM tools (New Relic)
   - Chaos engineering

---

<div align="center">

## 🏗️ **Enterprise Architecture**

**Scalable, secure, and maintainable system design**

🌟 **Built by Basuki** | 📧 bsknath@gmail.com | 🔗 [GitHub](https://github.com/basukinath)

*Comprehensive architecture documentation for enterprise-grade applications*

</div>