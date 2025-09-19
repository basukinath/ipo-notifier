# IPO Notifier API - Postman Collection
## Built by Basuki (bsknath@gmail.com)

## 🚀 Overview
Comprehensive Postman collection for the IPO Notifier enterprise platform featuring 25+ endpoints across analytics, AI predictions, admin operations, and real-time notifications.

## 📦 Latest Collection Features
- **OpenAPI 3.0 Integration** - Auto-generated from Swagger specification
- **Environment Variables** - Development, staging, and production configs
- **Authentication Support** - JWT token management
- **Test Scripts** - Automated response validation
- **Pre-request Scripts** - Dynamic data generation

## ⚡ Quick Setup
```bash
# 1. Import Collection
File → Import → IPO-Notifier-API.postman_collection.json

# 2. Import Environment
File → Import → IPO-Notifier-Environments.json

# 3. Set Active Environment
Select "IPO Notifier - Development" from dropdown

# 4. Configure Variables
baseUrl: http://localhost:8080
apiKey: your-api-key
jwtToken: (auto-populated after login)
```

## 📊 Collection Structure (25+ Endpoints)

### 🔍 **Analytics & Metrics** (8 endpoints)
- **GET** `/api/analytics/subscribers/stats` - Subscriber analytics
- **GET** `/api/analytics/subscribers/growth` - Growth metrics
- **GET** `/api/analytics/ipos/performance` - IPO performance data
- **GET** `/api/analytics/emails/stats` - Email delivery metrics
- **GET** `/api/analytics/system/health` - System health metrics
- **POST** `/api/analytics/events/track` - Event tracking
- **GET** `/api/analytics/reports/generate` - Custom reports
- **GET** `/api/analytics/dashboard/data` - Dashboard data

### 🤖 **AI Predictions** (5 endpoints)
- **GET** `/api/predictions/ipo-success` - IPO success prediction
- **GET** `/api/predictions/market-trends` - Market trend analysis
- **GET** `/api/predictions/subscriber-churn` - Churn prediction
- **GET** `/api/predictions/personalized` - User recommendations
- **GET** `/api/predictions/risk-assessment` - Risk scoring

### 👥 **Subscriber Management** (4 endpoints)
- **POST** `/api/subscribers` - Create subscription
- **POST/GET** `/api/subscribers/verify` - Email verification
- **POST/GET** `/api/subscribers/unsubscribe` - Remove subscription
- **PUT** `/api/subscribers/preferences` - Update preferences

### 📈 **IPO Data** (3 endpoints)
- **GET** `/api/ipos` - Get IPO listings (with filters)
- **GET** `/api/ipos/refresh` - Manual data refresh
- **GET** `/api/ipos/{id}` - Get specific IPO details

### 🔔 **Notifications** (4 endpoints)
- **POST** `/api/notifications/subscribe` - Subscribe to IPO notifications
- **PUT** `/api/notifications/preferences` - Update notification settings
- **GET** `/api/notifications/subscriptions` - Get user subscriptions
- **DELETE** `/api/notifications/unsubscribe` - Remove IPO subscription

### ⚙️ **Admin Operations** (4 endpoints)
- **GET** `/admin/digest/preview` - Preview digest email
- **POST** `/admin/digest/test` - Send test digest
- **POST** `/admin/digest/send` - Manual digest trigger
- **GET** `/admin/stats` - System statistics

### 🏥 **Health & Monitoring** (3 endpoints)
- **GET** `/actuator/health` - Application health
- **GET** `/actuator/info` - Application info
- **GET** `/actuator/prometheus` - Prometheus metrics

## 🔧 Environment Configuration

### Development Environment
```json
{
  "baseUrl": "http://localhost:8080",
  "environment": "development",
  "apiVersion": "v1",
  "timeout": 30000,
  "retries": 3
}
```

### Production Environment
```json
{
  "baseUrl": "https://api.iponotifier.com",
  "environment": "production",
  "apiVersion": "v1",
  "timeout": 10000,
  "retries": 1
}
```

## 🔐 Authentication Setup

### JWT Token Management
```javascript
// Pre-request Script (Collection Level)
if (!pm.environment.get("jwtToken")) {
    // Auto-login if token missing
    pm.sendRequest({
        url: pm.environment.get("baseUrl") + "/auth/login",
        method: 'POST',
        header: {'Content-Type': 'application/json'},
        body: {
            mode: 'raw',
            raw: JSON.stringify({
                email: pm.environment.get("userEmail"),
                password: pm.environment.get("userPassword")
            })
        }
    }, function(err, response) {
        if (response.code === 200) {
            const token = response.json().token;
            pm.environment.set("jwtToken", token);
        }
    });
}
```

## 🧪 Test Automation

### Response Validation Scripts
```javascript
// Test Script Example
pm.test("Status code is 200", function () {
    pm.response.to.have.status(200);
});

pm.test("Response has required fields", function () {
    const jsonData = pm.response.json();
    pm.expect(jsonData).to.have.property('data');
    pm.expect(jsonData).to.have.property('status');
});

pm.test("Response time is acceptable", function () {
    pm.expect(pm.response.responseTime).to.be.below(1000);
});
```

## 📊 Collection Variables

| Variable | Description | Example |
|----------|-------------|----------|
| `baseUrl` | API base URL | `http://localhost:8080` |
| `apiVersion` | API version | `v1` |
| `jwtToken` | Authentication token | `eyJhbGciOiJIUzI1NiIs...` |
| `userEmail` | Test user email | `bsknath@gmail.com` |
| `verificationToken` | Email verification token | `abc123def456` |
| `unsubscribeToken` | Unsubscribe token | `xyz789uvw012` |
| `testIpoId` | Sample IPO ID for testing | `1` |

## 🚀 Advanced Usage

### Automated Testing Workflow
```bash
# Run collection with Newman
newman run IPO-Notifier-API.postman_collection.json \
  -e IPO-Notifier-Development.postman_environment.json \
  --reporters cli,html \
  --reporter-html-export results.html
```

### CI/CD Integration
```yaml
# GitHub Actions Example
- name: Run Postman Tests
  run: |
    newman run postman/IPO-Notifier-API.postman_collection.json \
      -e postman/environments/development.json \
      --reporters junit,cli \
      --reporter-junit-export test-results.xml
```

## 📈 Performance Testing

### Load Testing Configuration
```javascript
// Pre-request Script for Load Testing
const loadTestConfig = {
    iterations: 100,
    delay: 100, // ms between requests
    concurrent: 10
};

pm.environment.set("loadTestConfig", JSON.stringify(loadTestConfig));
```

## 🔍 Monitoring & Debugging

### Request/Response Logging
```javascript
// Collection Pre-request Script
console.log(`🚀 ${pm.info.requestName}: ${pm.request.method} ${pm.request.url}`);
console.log(`📊 Environment: ${pm.environment.name}`);

// Collection Test Script
console.log(`✅ ${pm.info.requestName}: ${pm.response.status} (${pm.response.responseTime}ms)`);
if (pm.response.code !== 200) {
    console.log(`❌ Error: ${pm.response.text()}`);
}
```

## 📚 Usage Examples

### 1. Complete User Journey
```
1. POST /api/subscribers (Create account)
2. GET /api/subscribers/verify?token=... (Verify email)
3. GET /api/ipos (Browse IPOs)
4. POST /api/notifications/subscribe (Subscribe to IPO)
5. GET /api/analytics/subscribers/stats (View analytics)
```

### 2. Admin Workflow
```
1. GET /admin/stats (System overview)
2. GET /admin/digest/preview (Preview digest)
3. POST /admin/digest/test (Send test)
4. POST /admin/digest/send (Send to all)
5. GET /actuator/prometheus (Monitor metrics)
```

### 3. Analytics Dashboard
```
1. GET /api/analytics/dashboard/data (Dashboard data)
2. GET /api/analytics/subscribers/growth (Growth metrics)
3. GET /api/analytics/ipos/performance (IPO performance)
4. GET /api/predictions/market-trends (AI insights)
```

## 🛠️ Troubleshooting

### Common Issues
1. **401 Unauthorized** - Check JWT token validity
2. **404 Not Found** - Verify baseUrl and endpoint paths
3. **500 Server Error** - Check application logs
4. **Timeout** - Increase timeout in environment settings

### Debug Mode
```javascript
// Enable debug logging
pm.environment.set("debug", "true");

// Debug request details
if (pm.environment.get("debug") === "true") {
    console.log("Request Headers:", pm.request.headers);
    console.log("Request Body:", pm.request.body);
}
```

---

## 📞 Support
**Developer**: Basuki  
**Email**: bsknath@gmail.com  
**GitHub**: https://github.com/basukinath  

*This Postman collection provides comprehensive API testing capabilities for the IPO Notifier platform, supporting development, testing, and production workflows.*