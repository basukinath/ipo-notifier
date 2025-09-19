# 📚 IPO Notifier - Complete API Reference
## Built by Basuki (bsknath@gmail.com)

---

## 🎯 **API Overview**

**Base URL**: `http://localhost:8080`  
**API Version**: v1  
**Authentication**: JWT Bearer Token (for admin endpoints)  
**Content-Type**: `application/json`

---

## 📊 **Analytics APIs**

### **GET /api/analytics/subscribers/stats**
Get comprehensive subscriber statistics and metrics.

**Response:**
```json
{
  "totalSubscribers": 1250,
  "activeSubscribers": 1180,
  "verifiedSubscribers": 1150,
  "verificationRate": 92.0,
  "churnRate": 3.2,
  "growthData": [
    {"date": "2024-01-01", "count": 1000},
    {"date": "2024-01-02", "count": 1025}
  ]
}
```

### **GET /api/analytics/subscribers/growth**
Get subscriber growth metrics for specified period.

**Parameters:**
- `period` (optional): Time period (7d, 30d, 90d) - Default: 30d

**Response:**
```json
{
  "period": "30d",
  "totalGrowth": 250,
  "growthRate": 25.0,
  "dailyGrowth": [
    {"date": "2024-01-01", "newSubscribers": 15},
    {"date": "2024-01-02", "newSubscribers": 18}
  ]
}
```

### **GET /api/analytics/ipos/performance**
Get IPO performance analytics and trends.

**Parameters:**
- `period` (optional): Analysis period - Default: 30d
- `sector` (optional): Filter by sector

**Response:**
```json
{
  "totalIpos": 45,
  "successfulListings": 38,
  "successRate": 84.4,
  "averageGains": 15.2,
  "sectorPerformance": [
    {"sector": "Technology", "count": 12, "avgGains": 22.5},
    {"sector": "Healthcare", "count": 8, "avgGains": 18.3}
  ]
}
```

### **POST /api/analytics/events/track**
Track user interaction events for analytics.

**Request Body:**
```json
{
  "eventType": "PAGE_VIEW",
  "userId": 123,
  "eventData": "{\"page\":\"/ipos\"}",
  "sessionId": "sess_123456"
}
```

**Response:** `200 OK`

---

## 🤖 **AI Prediction APIs**

### **GET /api/predictions/ipo-success**
Get AI-powered IPO success prediction.

**Parameters:**
- `symbol` (required): IPO symbol or company identifier

**Response:**
```json
{
  "symbol": "TECHIN",
  "companyName": "Tech Innovations Ltd",
  "successProbability": 0.78,
  "riskScore": 0.22,
  "recommendation": "BUY",
  "confidence": 0.85,
  "factors": [
    {"factor": "Market Conditions", "impact": 0.3, "sentiment": "POSITIVE"},
    {"factor": "Company Financials", "impact": 0.4, "sentiment": "POSITIVE"},
    {"factor": "Sector Performance", "impact": 0.2, "sentiment": "NEUTRAL"}
  ],
  "predictedListingGains": 18.5
}
```

### **GET /api/predictions/market-trends**
Analyze market trends and predictions.

**Parameters:**
- `sector` (optional): Filter by sector
- `timeframe` (optional): Prediction timeframe (1m, 3m, 6m)

**Response:**
```json
{
  "sector": "TECHNOLOGY",
  "timeframe": "3m",
  "overallTrend": "BULLISH",
  "confidence": 0.72,
  "predictions": [
    {"metric": "IPO Volume", "prediction": "INCREASE", "confidence": 0.8},
    {"metric": "Average Gains", "prediction": "STABLE", "confidence": 0.65}
  ],
  "marketSentiment": {
    "overall": "POSITIVE",
    "score": 0.68,
    "newsAnalysis": "Positive market sentiment based on recent news"
  }
}
```

### **GET /api/predictions/subscriber-churn**
Predict subscriber churn probability.

**Parameters:**
- `userId` (optional): Specific user ID
- `segment` (optional): User segment analysis

**Response:**
```json
{
  "overallChurnRate": 0.05,
  "highRiskUsers": 25,
  "predictions": [
    {"userId": 123, "churnProbability": 0.75, "riskFactors": ["Low Engagement", "No Recent Activity"]},
    {"userId": 456, "churnProbability": 0.45, "riskFactors": ["Infrequent Logins"]}
  ],
  "retentionRecommendations": [
    "Increase email frequency for high-risk users",
    "Personalized IPO recommendations"
  ]
}
```

---

## 👥 **Subscriber Management APIs**

### **POST /api/subscribers**
Create new subscriber with email verification.

**Request Body:**
```json
{
  "email": "user@example.com",
  "name": "John Doe",
  "preferences": {
    "frequency": "DAILY",
    "categories": ["MAINBOARD", "SME"]
  }
}
```

**Response:**
```json
{
  "id": 123,
  "email": "user@example.com",
  "verified": false,
  "verificationToken": "abc123def456",
  "unsubscribeToken": "xyz789uvw012",
  "createdAt": "2024-01-15T10:30:00Z"
}
```

### **GET /api/subscribers/verify**
Verify subscriber email address.

**Parameters:**
- `token` (required): Verification token from email

**Response:**
```json
{
  "message": "Email verified successfully",
  "verified": true,
  "subscriberId": 123
}
```

### **POST /api/subscribers/verify**
Verify email via POST request.

**Request Body:**
```json
{
  "token": "abc123def456"
}
```

### **GET /api/subscribers/unsubscribe**
Unsubscribe via email link.

**Parameters:**
- `token` (required): Unsubscribe token

**Response:**
```json
{
  "message": "Successfully unsubscribed",
  "email": "user@example.com"
}
```

---

## 📈 **IPO Data APIs**

### **GET /api/ipos**
Get IPO listings with optional filtering.

**Parameters:**
- `from` (optional): Start date (YYYY-MM-DD)
- `to` (optional): End date (YYYY-MM-DD)
- `type` (optional): IPO type (MAINBOARD, SME)
- `status` (optional): IPO status (UPCOMING, OPEN, CLOSED, LISTED)

**Response:**
```json
{
  "data": [
    {
      "id": 1,
      "companyName": "Tech Innovations Ltd",
      "symbol": "TECHIN",
      "openDate": "2024-01-20",
      "closeDate": "2024-01-22",
      "listingDate": "2024-01-25",
      "priceBand": "₹100-120",
      "lotSize": 100,
      "issueSize": "₹500 Cr",
      "issueType": "MAINBOARD",
      "status": "UPCOMING",
      "sector": "Technology",
      "leadManager": "ABC Securities"
    }
  ],
  "totalCount": 45,
  "page": 1,
  "pageSize": 20
}
```

### **GET /api/ipos/{id}**
Get specific IPO details.

**Response:**
```json
{
  "id": 1,
  "companyName": "Tech Innovations Ltd",
  "symbol": "TECHIN",
  "openDate": "2024-01-20",
  "closeDate": "2024-01-22",
  "listingDate": "2024-01-25",
  "priceBand": "₹100-120",
  "lotSize": 100,
  "issueSize": "₹500 Cr",
  "issueType": "MAINBOARD",
  "status": "UPCOMING",
  "sector": "Technology",
  "leadManager": "ABC Securities",
  "companyDetails": {
    "description": "Leading technology company...",
    "website": "https://techinnovations.com",
    "employees": 5000,
    "revenue": "₹1000 Cr"
  },
  "financials": {
    "revenue": "₹1000 Cr",
    "profit": "₹150 Cr",
    "eps": "₹12.5"
  }
}
```

### **GET /api/ipos/refresh**
Manually refresh IPO data from external sources.

**Parameters:**
- `forceRefresh` (optional): Force refresh even if recently updated

**Response:**
```json
{
  "message": "IPO data refreshed successfully",
  "updatedCount": 15,
  "newCount": 3,
  "lastUpdated": "2024-01-15T10:30:00Z"
}
```

---

## 🔔 **Notification APIs**

### **POST /api/notifications/subscribe**
Subscribe to specific IPO notifications.

**Request Body:**
```json
{
  "email": "user@example.com",
  "ipoId": 1,
  "channels": ["EMAIL", "TELEGRAM", "SMS"],
  "preferences": {
    "reminderDays": [1, 3, 7],
    "priceAlerts": true,
    "statusUpdates": true
  }
}
```

**Response:**
```json
{
  "subscriptionId": 456,
  "message": "Successfully subscribed to IPO notifications",
  "channels": ["EMAIL", "TELEGRAM", "SMS"]
}
```

### **PUT /api/notifications/preferences**
Update notification preferences.

**Request Body:**
```json
{
  "email": "user@example.com",
  "channels": ["EMAIL", "SLACK", "WEBHOOK"],
  "webhookUrl": "https://hooks.slack.com/services/YOUR/WEBHOOK/URL",
  "telegramChatId": "123456789",
  "preferences": {
    "frequency": "IMMEDIATE",
    "quietHours": {
      "start": "22:00",
      "end": "08:00"
    }
  }
}
```

### **GET /api/notifications/subscriptions**
Get user's active subscriptions.

**Parameters:**
- `email` (required): User email address

**Response:**
```json
{
  "subscriptions": [
    {
      "id": 456,
      "ipoId": 1,
      "companyName": "Tech Innovations Ltd",
      "channels": ["EMAIL", "TELEGRAM"],
      "status": "ACTIVE",
      "createdAt": "2024-01-15T10:30:00Z"
    }
  ],
  "totalCount": 5
}
```

---

## ⚙️ **Admin APIs**

### **GET /admin/digest/preview**
Preview digest email content.

**Response:**
```html
<!DOCTYPE html>
<html>
<head><title>IPO Digest</title></head>
<body>
  <h1>Upcoming IPOs This Week</h1>
  <div class="ipo-item">
    <h2>Tech Innovations Ltd</h2>
    <p>Opens: Jan 20, 2024 | Price: ₹100-120</p>
  </div>
</body>
</html>
```

### **POST /admin/digest/test**
Send test digest email.

**Parameters:**
- `email` (required): Email address to send test

**Response:**
```json
{
  "message": "Test digest sent successfully",
  "email": "bsknath@gmail.com",
  "sentAt": "2024-01-15T10:30:00Z"
}
```

### **POST /admin/digest/send**
Send digest to all subscribers.

**Response:**
```json
{
  "runId": "digest_20240115_103000",
  "sent": 1180,
  "failed": 5,
  "status": "COMPLETED",
  "startedAt": "2024-01-15T10:30:00Z",
  "completedAt": "2024-01-15T10:35:00Z"
}
```

### **GET /admin/stats**
Get comprehensive system statistics.

**Response:**
```json
{
  "subscribers": {
    "total": 1250,
    "verified": 1180,
    "active": 1150
  },
  "ipos": {
    "total": 45,
    "upcoming": 12,
    "open": 3,
    "listed": 30
  },
  "notifications": {
    "sentToday": 2500,
    "successRate": 98.5,
    "channels": {
      "EMAIL": 2000,
      "SMS": 300,
      "TELEGRAM": 200
    }
  },
  "system": {
    "uptime": "15d 4h 30m",
    "memoryUsage": "65%",
    "cpuUsage": "25%",
    "dbConnections": 15
  }
}
```

---

## 🏥 **Health & Monitoring APIs**

### **GET /actuator/health**
Application health check.

**Response:**
```json
{
  "status": "UP",
  "components": {
    "db": {
      "status": "UP",
      "details": {
        "database": "MySQL",
        "validationQuery": "isValid()"
      }
    },
    "diskSpace": {
      "status": "UP",
      "details": {
        "total": 499963174912,
        "free": 91943821312,
        "threshold": 10485760
      }
    },
    "externalApi": {
      "status": "UP",
      "details": {
        "finnhub": "Available",
        "lastCheck": "2024-01-15T10:30:00Z"
      }
    }
  }
}
```

### **GET /actuator/info**
Application information.

**Response:**
```json
{
  "app": {
    "name": "IPO Notifier",
    "description": "Enterprise IPO Analytics Platform",
    "version": "1.0.0",
    "developer": "Basuki",
    "contact": "bsknath@gmail.com"
  },
  "build": {
    "version": "1.0.0",
    "time": "2024-01-15T10:00:00Z",
    "artifact": "ipo-notifier",
    "group": "com.ipodigest"
  },
  "git": {
    "branch": "main",
    "commit": {
      "id": "abc123",
      "time": "2024-01-15T09:00:00Z"
    }
  }
}
```

### **GET /actuator/prometheus**
Prometheus metrics endpoint.

**Response:**
```
# HELP ipo_notifier_emails_sent_total Total number of emails sent
# TYPE ipo_notifier_emails_sent_total counter
ipo_notifier_emails_sent_total{type="digest"} 15420.0
ipo_notifier_emails_sent_total{type="verification"} 1250.0

# HELP ipo_notifier_active_subscribers Number of active subscribers
# TYPE ipo_notifier_active_subscribers gauge
ipo_notifier_active_subscribers 1180.0

# HELP http_server_requests_duration_seconds HTTP request duration
# TYPE http_server_requests_duration_seconds histogram
http_server_requests_duration_seconds_bucket{method="GET",status="200",uri="/api/ipos",le="0.1"} 1500.0
```

---

## 🌐 **WebSocket APIs**

### **Connection Endpoint**
**URL**: `/ws`  
**Protocol**: SockJS + STOMP

### **Subscribe to IPO Updates**
```javascript
stompClient.subscribe('/topic/ipo-updates', function(message) {
    const update = JSON.parse(message.body);
    // Handle IPO updates
});
```

**Message Format:**
```json
{
  "type": "IPO_UPDATE",
  "data": {
    "id": 1,
    "companyName": "Tech Innovations Ltd",
    "status": "OPEN",
    "currentSubscription": 1.5
  },
  "timestamp": 1705312200000
}
```

### **Subscribe to Personal Notifications**
```javascript
stompClient.subscribe('/queue/personal', function(message) {
    const notification = JSON.parse(message.body);
    // Handle personal notifications
});
```

### **Send Messages**
```javascript
stompClient.send('/app/subscribe', {}, JSON.stringify({
    action: 'SUBSCRIBE_IPO_UPDATES'
}));
```

---

## 🔐 **Authentication**

### **JWT Token Format**
```
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

### **Token Payload**
```json
{
  "sub": "admin@example.com",
  "iat": 1705312200,
  "exp": 1705398600,
  "roles": ["ADMIN"]
}
```

---

## 📝 **Error Responses**

### **Standard Error Format**
```json
{
  "timestamp": "2024-01-15T10:30:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/api/subscribers",
  "details": [
    {
      "field": "email",
      "message": "Email is required"
    }
  ]
}
```

### **Common HTTP Status Codes**
- `200 OK` - Request successful
- `201 Created` - Resource created
- `400 Bad Request` - Invalid request data
- `401 Unauthorized` - Authentication required
- `403 Forbidden` - Insufficient permissions
- `404 Not Found` - Resource not found
- `429 Too Many Requests` - Rate limit exceeded
- `500 Internal Server Error` - Server error

---

## 📊 **Rate Limiting**

### **Default Limits**
- **Public APIs**: 100 requests/minute
- **Admin APIs**: 50 requests/minute
- **Analytics APIs**: 200 requests/minute

### **Rate Limit Headers**
```
X-RateLimit-Limit: 100
X-RateLimit-Remaining: 95
X-RateLimit-Reset: 1705312800
```

---

<div align="center">

## 📚 **Complete API Reference**

**25+ endpoints covering all platform functionality**

🌟 **Built by Basuki** | 📧 bsknath@gmail.com | 🔗 [GitHub](https://github.com/basukinath)

*Interactive API testing available at: http://localhost:8080/swagger-ui.html*

</div>