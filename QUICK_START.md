# 🚀 IPO Notifier - Quick Start Guide
## Built by Basuki (bsknath@gmail.com)

---

## ⚡ **One-Click Setup (Recommended)**

### **Step 1: Clone & Setup**
```bash
git clone https://github.com/basukinath/ipo-notifier.git
cd ipo-notifier
./setup.sh
```

### **Step 2: Configure (First Run Only)**
The setup script will create `.env` file. Edit it with your details:

```bash
# Edit the .env file
nano .env

# Required fields:
MAIL_USERNAME=your-email@gmail.com
MAIL_PASSWORD=your-gmail-app-password
FINNHUB_API_KEY=your-finnhub-api-key
```

### **Step 3: Run Setup Again**
```bash
./setup.sh
```

### **Step 4: Access Application**
- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **Grafana**: http://localhost:3000 (admin/admin123)

---

## 🎯 **What You Need (Minimal Setup)**

### **Required (2 minutes setup):**
1. **Gmail App Password** - For email notifications
   - Go to Google Account Settings → Security → 2-Step Verification → App Passwords
   - Generate password for "Mail"

2. **Finnhub API Key** - For IPO data (FREE)
   - Visit: https://finnhub.io/register
   - Sign up and get free API key

### **Optional (Advanced features):**
- Telegram Bot Token (for Telegram notifications)
- Twilio Account (for SMS/WhatsApp)
- Slack/Discord Webhooks

---

## 📋 **Manual Setup (If Preferred)**

### **Prerequisites**
- Docker & Docker Compose
- Git

### **Steps**
```bash
# 1. Clone repository
git clone https://github.com/basukinath/ipo-notifier.git
cd ipo-notifier

# 2. Create environment file
cp .env.example .env

# 3. Edit configuration (REQUIRED)
nano .env
# Set: MAIL_USERNAME, MAIL_PASSWORD, FINNHUB_API_KEY

# 4. Start application
docker-compose -f docker-compose.prod.yml up -d

# 5. Start monitoring (optional)
docker-compose -f docker-compose.monitoring.yml up -d

# 6. Check health
curl http://localhost:8080/actuator/health
```

---

## 🔧 **Configuration Details**

### **Single Configuration File: `.env`**
All settings are in ONE file - no need to edit multiple files!

```bash
# Database (auto-configured)
MYSQL_ROOT_PASSWORD=rootpassword123
MYSQL_DATABASE=ipo_notifier
MYSQL_USER=ipouser
MYSQL_PASSWORD=ipopassword123

# Email (REQUIRED)
MAIL_USERNAME=your-email@gmail.com
MAIL_PASSWORD=your-gmail-app-password

# IPO Data (REQUIRED - FREE)
FINNHUB_API_KEY=your-finnhub-api-key

# Optional Notifications
TELEGRAM_BOT_TOKEN=your-telegram-bot-token
TWILIO_ACCOUNT_SID=your-twilio-sid
SLACK_WEBHOOK_URL=your-slack-webhook
```

---

## 🌐 **Access Points After Setup**

| Service | URL | Credentials |
|---------|-----|-------------|
| **API Documentation** | http://localhost:8080/swagger-ui.html | None |
| **Application** | http://localhost:8080 | None |
| **Monitoring Dashboard** | http://localhost:3000 | admin/admin123 |
| **Metrics** | http://localhost:9090 | None |
| **Health Check** | http://localhost:8080/actuator/health | None |

---

## 🧪 **Quick Test**

### **Test API Endpoints**
```bash
# Health check
curl http://localhost:8080/actuator/health

# Get IPO data
curl http://localhost:8080/api/ipos

# Subscribe to notifications
curl -X POST http://localhost:8080/api/subscribers \
  -H "Content-Type: application/json" \
  -d '{"email":"test@example.com"}'

# View analytics
curl http://localhost:8080/api/analytics/subscribers/stats
```

### **Test Real-time Features**
1. Open: http://localhost:8080/swagger-ui.html
2. Try WebSocket endpoints
3. Check real-time dashboard updates

---

## 🛠️ **Useful Commands**

### **Application Management**
```bash
# View logs
docker-compose -f docker-compose.prod.yml logs -f

# Restart application
docker-compose -f docker-compose.prod.yml restart

# Stop all services
docker-compose -f docker-compose.prod.yml down

# Update application
git pull
docker-compose -f docker-compose.prod.yml up -d --build
```

### **Database Access**
```bash
# Connect to database
docker exec -it ipo-notifier-mysql-prod mysql -u root -p

# View tables
USE ipo_notifier;
SHOW TABLES;
```

### **Monitoring**
```bash
# View Prometheus metrics
curl http://localhost:8080/actuator/prometheus

# Check application metrics
curl http://localhost:8080/actuator/metrics
```

---

## 🚨 **Troubleshooting**

### **Common Issues**

#### **1. Application won't start**
```bash
# Check logs
docker-compose -f docker-compose.prod.yml logs app

# Common fixes:
# - Verify .env file has correct values
# - Check if ports 8080, 3306 are available
# - Ensure Docker has enough memory (4GB+)
```

#### **2. Email notifications not working**
```bash
# Check email configuration
# - Use Gmail App Password (not regular password)
# - Enable 2-factor authentication on Gmail
# - Check MAIL_USERNAME and MAIL_PASSWORD in .env
```

#### **3. IPO data not loading**
```bash
# Check Finnhub API key
# - Verify FINNHUB_API_KEY in .env
# - Check API key is active at finnhub.io
# - Check application logs for API errors
```

#### **4. Database connection issues**
```bash
# Reset database
docker-compose -f docker-compose.prod.yml down -v
docker-compose -f docker-compose.prod.yml up -d
```

### **Get Help**
- Check logs: `docker-compose logs -f`
- Review configuration: `cat .env`
- Test connectivity: `curl http://localhost:8080/actuator/health`

---

## 📊 **What's Included**

### **Core Features**
- ✅ **25+ REST API Endpoints**
- ✅ **Real-time WebSocket Updates**
- ✅ **Multi-channel Notifications** (Email, SMS, Telegram, Slack)
- ✅ **AI-powered Predictions**
- ✅ **Comprehensive Analytics**
- ✅ **Interactive API Documentation**

### **Enterprise Features**
- ✅ **Production-ready Monitoring** (Prometheus + Grafana)
- ✅ **Security** (JWT, CORS, Input Validation)
- ✅ **Performance Optimization** (Caching, Connection Pooling)
- ✅ **Error Handling** & Logging
- ✅ **Database Migrations**
- ✅ **Health Checks**

### **Developer Experience**
- ✅ **One-click Setup**
- ✅ **Swagger UI** for API testing
- ✅ **Postman Collection**
- ✅ **Comprehensive Documentation**
- ✅ **Docker Containerization**

---

## 🎯 **Next Steps**

### **After Setup**
1. **Explore APIs** - Visit Swagger UI
2. **Test Notifications** - Subscribe with your email
3. **View Analytics** - Check Grafana dashboards
4. **Build Frontend** - Use the REST APIs
5. **Customize** - Modify configuration as needed

### **For Development**
1. **API Integration** - Use OpenAPI spec to generate clients
2. **Real-time Features** - Implement WebSocket connections
3. **Custom Analytics** - Build dashboards using analytics APIs
4. **Mobile Apps** - Use REST APIs for mobile development

---

<div align="center">

## ✅ **Ready to Go!**

**The IPO Notifier is now running and ready for use!**

🌟 **Built by Basuki** | 📧 bsknath@gmail.com | 🔗 [GitHub](https://github.com/basukinath)

*Enterprise-grade IPO analytics platform with one-click setup*

</div>