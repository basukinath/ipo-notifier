#!/bin/bash

# ========================================
# IPO Notifier - One-Click Setup Script
# Built by Basuki (bsknath@gmail.com)
# ========================================

set -e

echo "🚀 IPO Notifier - One-Click Setup"
echo "Built by Basuki (bsknath@gmail.com)"
echo "========================================"

# Check if .env exists
if [ ! -f .env ]; then
    echo "📋 Creating .env file from template..."
    cp .env.example .env
    echo "✅ .env file created!"
    echo ""
    echo "⚠️  IMPORTANT: Please edit .env file with your configuration:"
    echo "   - Set your email credentials (MAIL_USERNAME, MAIL_PASSWORD)"
    echo "   - Get free Finnhub API key from: https://finnhub.io/register"
    echo "   - Configure optional notification channels"
    echo ""
    echo "After editing .env, run this script again!"
    exit 1
fi

echo "📋 Checking configuration..."

# Check required variables
source .env

if [ -z "$MAIL_USERNAME" ] || [ "$MAIL_USERNAME" = "bsknath@gmail.com" ]; then
    echo "❌ Please set MAIL_USERNAME in .env file"
    exit 1
fi

if [ -z "$MAIL_PASSWORD" ] || [ "$MAIL_PASSWORD" = "your-gmail-app-password" ]; then
    echo "❌ Please set MAIL_PASSWORD in .env file"
    exit 1
fi

if [ -z "$FINNHUB_API_KEY" ] || [ "$FINNHUB_API_KEY" = "your-finnhub-api-key" ]; then
    echo "❌ Please set FINNHUB_API_KEY in .env file"
    echo "   Get free API key from: https://finnhub.io/register"
    exit 1
fi

echo "✅ Configuration looks good!"

# Check if Docker is running
if ! docker info > /dev/null 2>&1; then
    echo "❌ Docker is not running. Please start Docker and try again."
    exit 1
fi

echo "✅ Docker is running!"

# Create necessary directories
echo "📁 Creating directories..."
mkdir -p mysql-config
mkdir -p ssl
mkdir -p docker/prometheus
mkdir -p docker/grafana/dashboards
mkdir -p docker/alertmanager

echo "✅ Directories created!"

# Generate SSL certificates for development
if [ ! -f ssl/cert.pem ]; then
    echo "🔒 Generating SSL certificates..."
    openssl req -x509 -nodes -days 365 -newkey rsa:2048 \
        -keyout ssl/key.pem -out ssl/cert.pem \
        -subj "/C=IN/ST=State/L=City/O=IPONotifier/CN=localhost" > /dev/null 2>&1
    echo "✅ SSL certificates generated!"
fi

# Build and start services
echo "🐳 Building and starting services..."
echo "This may take a few minutes on first run..."

# Start main application
docker-compose -f docker-compose.prod.yml up -d

echo "⏳ Waiting for services to start..."
sleep 30

# Check if application is healthy
echo "🏥 Checking application health..."
for i in {1..10}; do
    if curl -s http://localhost:8080/actuator/health > /dev/null; then
        echo "✅ Application is healthy!"
        break
    fi
    echo "⏳ Waiting for application... ($i/10)"
    sleep 10
done

# Start monitoring stack (optional)
echo "📊 Starting monitoring stack..."
docker-compose -f docker-compose.monitoring.yml up -d

echo ""
echo "🎉 IPO Notifier Setup Complete!"
echo "========================================"
echo ""
echo "🌐 Access Points:"
echo "   • Swagger UI:  http://localhost:8080/swagger-ui.html"
echo "   • Application: http://localhost:8080"
echo "   • Grafana:     http://localhost:3000 (admin/admin123)"
echo "   • Prometheus:  http://localhost:9090"
echo ""
echo "📊 Quick Test:"
echo "   curl http://localhost:8080/actuator/health"
echo ""
echo "📖 Documentation:"
echo "   • README.md - Complete project overview"
echo "   • SWAGGER_API_DOCUMENTATION.md - API guide"
echo "   • MONITORING_SETUP.md - Monitoring guide"
echo ""
echo "🛠️ Useful Commands:"
echo "   • View logs:    docker-compose -f docker-compose.prod.yml logs -f"
echo "   • Stop all:     docker-compose -f docker-compose.prod.yml down"
echo "   • Restart:      docker-compose -f docker-compose.prod.yml restart"
echo ""
echo "✅ Setup completed successfully!"
echo "Built by Basuki (bsknath@gmail.com)"