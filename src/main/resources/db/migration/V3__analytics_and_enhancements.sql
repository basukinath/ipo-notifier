-- Analytics tables
CREATE TABLE user_events (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT,
    event_type VARCHAR(50) NOT NULL,
    event_data JSON,
    timestamp DATETIME NOT NULL,
    session_id VARCHAR(100),
    ip_address VARCHAR(45),
    INDEX idx_user_events_user_id (user_id),
    INDEX idx_user_events_event_type (event_type),
    INDEX idx_user_events_timestamp (timestamp)
);

CREATE TABLE ipo_performance_metrics (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    ipo_id BIGINT NOT NULL,
    listing_date DATE NOT NULL,
    listing_price DECIMAL(10,2),
    first_day_close DECIMAL(10,2),
    subscription_rate DECIMAL(5,2),
    created_at DATETIME NOT NULL,
    INDEX idx_ipo_performance_ipo_id (ipo_id),
    INDEX idx_ipo_performance_listing_date (listing_date)
);

CREATE TABLE email_engagement (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    email_log_id BIGINT NOT NULL,
    event_type ENUM('SENT', 'DELIVERED', 'OPENED', 'CLICKED', 'BOUNCED', 'UNSUBSCRIBED') NOT NULL,
    timestamp DATETIME NOT NULL,
    user_agent TEXT,
    ip_address VARCHAR(45),
    INDEX idx_email_engagement_email_log_id (email_log_id),
    INDEX idx_email_engagement_event_type (event_type),
    INDEX idx_email_engagement_timestamp (timestamp)
);

-- User preferences table
CREATE TABLE user_preferences (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    subscriber_id BIGINT NOT NULL UNIQUE,
    min_price DECIMAL(10,2),
    max_price DECIMAL(10,2),
    min_issue_size DECIMAL(15,2),
    max_issue_size DECIMAL(15,2),
    notification_frequency ENUM('IMMEDIATE', 'DAILY', 'WEEKLY') DEFAULT 'DAILY',
    digest_enabled BOOLEAN DEFAULT TRUE,
    breaking_news_enabled BOOLEAN DEFAULT TRUE,
    created_at DATETIME NOT NULL,
    updated_at DATETIME NOT NULL,
    FOREIGN KEY (subscriber_id) REFERENCES subscribers(id) ON DELETE CASCADE
);

CREATE TABLE user_ipo_types (
    preferences_id BIGINT NOT NULL,
    ipo_type ENUM('MAINBOARD', 'SME') NOT NULL,
    FOREIGN KEY (preferences_id) REFERENCES user_preferences(id) ON DELETE CASCADE
);

CREATE TABLE user_sectors (
    preferences_id BIGINT NOT NULL,
    sector VARCHAR(100) NOT NULL,
    FOREIGN KEY (preferences_id) REFERENCES user_preferences(id) ON DELETE CASCADE
);

-- Enhanced IPO events table updates
ALTER TABLE ipo_events ADD COLUMN sector VARCHAR(100);
ALTER TABLE ipo_events ADD COLUMN lead_managers TEXT;
ALTER TABLE ipo_events ADD COLUMN market_maker VARCHAR(255);
ALTER TABLE ipo_events ADD COLUMN risk_factors TEXT;

-- Indexes for performance
CREATE INDEX idx_subscribers_created_at ON subscribers(created_at);
CREATE INDEX idx_subscribers_verified ON subscribers(verified);
CREATE INDEX idx_subscribers_unsubscribed ON subscribers(unsubscribed);
CREATE INDEX idx_ipo_events_sector ON ipo_events(sector);
CREATE INDEX idx_ipo_events_type_status ON ipo_events(type, status);

-- Sample data for testing
INSERT INTO ipo_performance_metrics (ipo_id, listing_date, listing_price, first_day_close, subscription_rate, created_at) VALUES
(1, '2024-01-15', 180.00, 220.50, 3.25, NOW()),
(2, '2024-01-20', 300.00, 285.75, 2.80, NOW()),
(3, '2024-01-25', 210.00, 245.25, 4.15, NOW());

INSERT INTO user_events (user_id, event_type, event_data, timestamp, session_id, ip_address) VALUES
(1, 'PAGE_VIEW', '{"page": "/ipos", "duration": 45}', NOW(), 'sess_123', '192.168.1.1'),
(1, 'EMAIL_OPEN', '{"email_id": 1}', NOW(), 'sess_123', '192.168.1.1'),
(2, 'SUBSCRIPTION', '{"ipo_id": 1}', NOW(), 'sess_456', '192.168.1.2');

INSERT INTO email_engagement (email_log_id, event_type, timestamp, user_agent, ip_address) VALUES
(1, 'SENT', NOW(), 'Mozilla/5.0', '192.168.1.1'),
(1, 'DELIVERED', NOW(), 'Mozilla/5.0', '192.168.1.1'),
(1, 'OPENED', NOW(), 'Mozilla/5.0', '192.168.1.1'),
(2, 'SENT', NOW(), 'Chrome/91.0', '192.168.1.2'),
(2, 'DELIVERED', NOW(), 'Chrome/91.0', '192.168.1.2');