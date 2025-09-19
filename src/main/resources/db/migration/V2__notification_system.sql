-- Add notification system tables

-- Add new columns to ipo_events table
ALTER TABLE ipo_events 
ADD COLUMN listing_date DATE,
ADD COLUMN listing_price DECIMAL(15,2),
ADD COLUMN final_notification_sent BOOLEAN NOT NULL DEFAULT FALSE;

-- IPO subscriptions table
CREATE TABLE ipo_subscriptions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    subscriber_id BIGINT NOT NULL,
    ipo_event_id BIGINT NOT NULL,
    notification_frequency VARCHAR(20) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    last_notification_sent DATETIME,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (subscriber_id) REFERENCES subscribers(id) ON DELETE CASCADE,
    FOREIGN KEY (ipo_event_id) REFERENCES ipo_events(id) ON DELETE CASCADE,
    CONSTRAINT uk_subscriber_ipo UNIQUE (subscriber_id, ipo_event_id),
    INDEX idx_ipo_subscriptions_subscriber (subscriber_id),
    INDEX idx_ipo_subscriptions_ipo (ipo_event_id),
    INDEX idx_ipo_subscriptions_active (active)
);

-- Notification preferences table
CREATE TABLE notification_preferences (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    subscriber_id BIGINT NOT NULL,
    channel_type VARCHAR(20) NOT NULL,
    contact_info VARCHAR(255) NOT NULL,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    verified BOOLEAN NOT NULL DEFAULT FALSE,
    verification_token VARCHAR(255),
    verification_token_expiry DATETIME,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (subscriber_id) REFERENCES subscribers(id) ON DELETE CASCADE,
    CONSTRAINT uk_subscriber_channel UNIQUE (subscriber_id, channel_type),
    INDEX idx_notification_preferences_subscriber (subscriber_id),
    INDEX idx_notification_preferences_channel (channel_type),
    INDEX idx_notification_preferences_enabled (enabled)
);

-- IPO news articles table
CREATE TABLE ipo_news_articles (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    ipo_event_id BIGINT NOT NULL,
    title VARCHAR(500) NOT NULL,
    summary TEXT,
    url VARCHAR(1000) NOT NULL,
    source VARCHAR(100) NOT NULL,
    published_at DATETIME NOT NULL,
    sentiment_score DECIMAL(3,2),
    category VARCHAR(20),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (ipo_event_id) REFERENCES ipo_events(id) ON DELETE CASCADE,
    INDEX idx_ipo_news_ipo (ipo_event_id),
    INDEX idx_ipo_news_published (published_at),
    INDEX idx_ipo_news_category (category)
);

-- Update email_logs table to support multiple notification types
ALTER TABLE email_logs 
ADD COLUMN notification_type VARCHAR(20) DEFAULT 'EMAIL',
ADD COLUMN channel_type VARCHAR(20) DEFAULT 'EMAIL';

-- Add indexes for better performance
CREATE INDEX idx_ipo_events_status_final_notification ON ipo_events(status, final_notification_sent);
CREATE INDEX idx_ipo_events_listing_date ON ipo_events(listing_date);
CREATE INDEX idx_ipo_subscriptions_frequency ON ipo_subscriptions(notification_frequency);
CREATE INDEX idx_ipo_subscriptions_last_notification ON ipo_subscriptions(last_notification_sent);