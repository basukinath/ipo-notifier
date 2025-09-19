-- Initial schema creation
CREATE TABLE ipo_events (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    company_name VARCHAR(255) NOT NULL,
    symbol VARCHAR(20),
    type VARCHAR(20) NOT NULL,
    open_date DATE,
    close_date DATE,
    price_band_min DECIMAL(15,2),
    price_band_max DECIMAL(15,2),
    lot_size INT,
    issue_size DECIMAL(15,2),
    registrar VARCHAR(255),
    status VARCHAR(20) NOT NULL,
    last_verified_at DATETIME,
    hash_fingerprint VARCHAR(255) NOT NULL UNIQUE,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_ipo_status (status),
    INDEX idx_ipo_open_date (open_date),
    INDEX idx_ipo_type (type)
);

CREATE TABLE ipo_exchanges (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    ipo_event_id BIGINT NOT NULL,
    exchange VARCHAR(50) NOT NULL,
    FOREIGN KEY (ipo_event_id) REFERENCES ipo_events(id) ON DELETE CASCADE,
    INDEX idx_ipo_exchanges_ipo_id (ipo_event_id)
);

CREATE TABLE ipo_source_urls (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    ipo_event_id BIGINT NOT NULL,
    url VARCHAR(512) NOT NULL,
    FOREIGN KEY (ipo_event_id) REFERENCES ipo_events(id) ON DELETE CASCADE,
    INDEX idx_ipo_source_urls_ipo_id (ipo_event_id)
);

CREATE TABLE subscribers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(255) NOT NULL,
    verified BOOLEAN NOT NULL DEFAULT FALSE,
    verification_token VARCHAR(255),
    verification_token_expiry DATETIME,
    unsubscribed BOOLEAN NOT NULL DEFAULT FALSE,
    unsubscribe_token VARCHAR(255),
    preferences_json TEXT,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_subscriber_email UNIQUE (email),
    INDEX idx_subscriber_verified (verified),
    INDEX idx_subscriber_unsubscribed (unsubscribed),
    INDEX idx_subscriber_verification_token (verification_token)
);

CREATE TABLE digest_runs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    run_date DATE NOT NULL,
    window_start DATE NOT NULL,
    window_end DATE NOT NULL,
    count_sent INT,
    status VARCHAR(20) NOT NULL,
    error_summary TEXT,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_digest_run_date UNIQUE (run_date),
    INDEX idx_digest_status (status)
);

CREATE TABLE email_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    digest_run_id BIGINT,
    subscriber_id BIGINT,
    email VARCHAR(255) NOT NULL,
    subject VARCHAR(255) NOT NULL,
    status VARCHAR(20) NOT NULL,
    error_message TEXT,
    sent_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (digest_run_id) REFERENCES digest_runs(id) ON DELETE SET NULL,
    FOREIGN KEY (subscriber_id) REFERENCES subscribers(id) ON DELETE SET NULL,
    INDEX idx_email_logs_digest_run (digest_run_id),
    INDEX idx_email_logs_subscriber (subscriber_id),
    INDEX idx_email_logs_status (status)
);