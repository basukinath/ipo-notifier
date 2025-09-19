# IPO Notifier - Monitoring Setup Guide
## Built by Basuki (basuki@basuki.com)

## 🔧 **Monitoring Stack Overview**

### Components Implemented
- **Prometheus** - Metrics collection and storage
- **Grafana** - Visualization and dashboards
- **Alertmanager** - Alert routing and notifications
- **Node Exporter** - System metrics
- **MDC Logging** - Structured logging with correlation IDs

## 📊 **Metrics Available**

### Business Metrics
```
ipo_notifier_emails_sent_total - Total emails sent
ipo_notifier_data_fetch_total - IPO data fetch operations
ipo_notifier_subscriber_registrations_total - New registrations
ipo_notifier_active_subscribers - Current active subscribers
ipo_notifier_total_ipos - Total IPOs in system
ipo_notifier_email_queue_size - Email queue backlog
```

### Application Metrics
```
http_server_requests_total - HTTP request count
http_server_requests_duration_seconds - Response times
jvm_memory_used_bytes - JVM memory usage
jvm_gc_collection_seconds - Garbage collection metrics
```

### System Metrics (via Node Exporter)
```
node_cpu_seconds_total - CPU usage
node_memory_MemAvailable_bytes - Available memory
node_filesystem_avail_bytes - Disk space
node_network_receive_bytes_total - Network I/O
```

## 🚀 **Quick Start**

### 1. Start Monitoring Stack
```bash
# Start Prometheus, Grafana, and Alertmanager
docker-compose -f docker-compose.monitoring.yml up -d

# Start the application with monitoring enabled
docker-compose -f docker-compose.prod.yml up -d
```

### 2. Access Dashboards
- **Grafana**: http://localhost:3000 (admin/admin123)
- **Prometheus**: http://localhost:9090
- **Alertmanager**: http://localhost:9093

### 3. View Metrics
```bash
# Application metrics endpoint
curl http://localhost:8080/actuator/prometheus

# Health check
curl http://localhost:8080/actuator/health
```

## 📈 **Grafana Dashboard**

### Pre-configured Panels
1. **HTTP Requests Rate** - Real-time request throughput
2. **Response Time (95th percentile)** - Application performance
3. **Active Subscribers** - Business metric
4. **Total IPOs** - Data volume tracking
5. **Email Queue Size** - Processing backlog
6. **Emails Sent Rate** - Email delivery metrics
7. **IPO Data Fetch Rate** - Data ingestion metrics
8. **JVM Memory Usage** - Application health

### Custom Queries
```promql
# Error rate
rate(http_server_requests_total{status=~"5.."}[5m])

# Email processing time
histogram_quantile(0.95, rate(ipo_notifier_email_processing_duration_bucket[5m]))

# Subscriber growth rate
increase(ipo_notifier_subscriber_registrations_total[1h])
```

## 🚨 **Alerting Rules**

### Critical Alerts
- **ApplicationDown** - Service unavailable
- **HighErrorRate** - >10% error rate for 5 minutes
- **HighResponseTime** - 95th percentile >1s for 5 minutes

### Warning Alerts
- **EmailQueueBacklog** - Queue size >1000 for 2 minutes
- **LowActiveSubscribers** - <10 active subscribers for 10 minutes

### Alert Configuration
```yaml
# Edit docker/alertmanager/alertmanager.yml
receivers:
  - name: 'email-alerts'
    email_configs:
      - to: 'admin@yourcompany.com'
        subject: 'IPO Notifier Alert'
```

## 🔍 **MDC Logging**

### Log Format
```
2024-01-15 10:30:45 [http-nio-8080-exec-1] INFO [req123] [user456] [sess789] [192.168.1.1] c.i.n.controller.AdminController - Processing digest request
```

### MDC Fields
- **requestId** - Unique request identifier
- **userId** - User performing the action
- **sessionId** - HTTP session ID
- **ipAddress** - Client IP address

### Usage in Code
```java
// Set user context
MDCConfig.setUserId("user123");

// Log with context
log.info("Processing user request");

// Clear context
MDCConfig.clearUserId();
```

## 📊 **Custom Metrics Integration**

### Adding New Metrics
```java
@Service
public class MyService {
    private final MetricsService metricsService;
    
    public void processData() {
        Timer.Sample sample = metricsService.startDataProcessingTimer();
        try {
            // Process data
            metricsService.incrementDataProcessed();
        } finally {
            metricsService.stopDataProcessingTimer(sample);
        }
    }
}
```

### Counter Metrics
```java
metricsService.incrementEmailsSent("digest");
metricsService.incrementIpoDataFetch("finnhub");
metricsService.incrementSubscriberRegistration();
```

### Gauge Metrics
```java
metricsService.updateActiveSubscribers(1250);
metricsService.updateTotalIpos(45);
metricsService.updateEmailQueueSize(150);
```

## 🔧 **Configuration**

### Prometheus Scraping
```yaml
# prometheus.yml
scrape_configs:
  - job_name: 'ipo-notifier'
    metrics_path: '/actuator/prometheus'
    scrape_interval: 10s
    static_configs:
      - targets: ['ipo-notifier:8080']
```

### Application Properties
```properties
# Enable Prometheus metrics
management.endpoints.web.exposure.include=prometheus,health,info
management.endpoint.prometheus.enabled=true
management.metrics.export.prometheus.enabled=true

# MDC logging pattern
logging.pattern.console=%d{yyyy-MM-dd HH:mm:ss} [%thread] %-5level [%X{requestId:-}] [%X{userId:-}] %logger{36} - %msg%n
```

## 📈 **Performance Monitoring**

### Key Performance Indicators
1. **Response Time** - <200ms average
2. **Error Rate** - <1% of requests
3. **Email Delivery** - >98% success rate
4. **Data Freshness** - IPO data updated every 6 hours
5. **System Resources** - <80% CPU/Memory usage

### Capacity Planning
- Monitor subscriber growth trends
- Track email queue patterns
- Analyze peak usage times
- Plan scaling based on metrics

## 🛠 **Troubleshooting**

### Common Issues
1. **High Memory Usage** - Check JVM heap settings
2. **Slow Response Times** - Review database queries
3. **Email Queue Backlog** - Scale email processing
4. **Missing Metrics** - Verify actuator endpoints

### Debug Commands
```bash
# Check metrics endpoint
curl http://localhost:8080/actuator/prometheus | grep ipo_notifier

# View application logs with MDC
docker logs ipo-notifier-app | grep "req123"

# Prometheus query
curl 'http://localhost:9090/api/v1/query?query=up{job="ipo-notifier"}'
```

## 🔄 **Maintenance**

### Regular Tasks
1. **Review Dashboards** - Weekly performance review
2. **Update Alert Thresholds** - Based on growth patterns
3. **Clean Old Metrics** - Prometheus retention policy
4. **Backup Grafana** - Dashboard configurations

### Scaling Considerations
- Add more Prometheus instances for HA
- Use Grafana clustering for high availability
- Implement log aggregation (ELK stack)
- Consider distributed tracing (Jaeger/Zipkin)

The monitoring setup provides comprehensive observability into the IPO Notifier application with real-time metrics, alerting, and structured logging for effective operations and troubleshooting.