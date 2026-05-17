DROP TABLE IF EXISTS subscription_audit_log;
DROP TABLE IF EXISTS tier_eligibility;
DROP TABLE IF EXISTS user_order_stats;
DROP TABLE IF EXISTS user_subscription;
DROP TABLE IF EXISTS tier_qualification_rule;
DROP TABLE IF EXISTS tier_qualification_config;
DROP TABLE IF EXISTS tier_benefit;
DROP TABLE IF EXISTS tier_pricing;
DROP TABLE IF EXISTS qualification_rule_type;
DROP TABLE IF EXISTS benefit_type;
DROP TABLE IF EXISTS membership_duration;
DROP TABLE IF EXISTS membership_tier;
DROP TABLE IF EXISTS app_user;

CREATE TABLE app_user (
    user_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE,
    name VARCHAR(100),
    phone VARCHAR(20),
    cohort VARCHAR(50),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE membership_tier (
    tier_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE,
    display_name VARCHAR(100) NOT NULL,
    description TEXT,
    priority INT NOT NULL,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE membership_duration (
    duration_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE,
    display_name VARCHAR(100) NOT NULL,
    duration_days INT NOT NULL,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE benefit_type (
    benefit_type_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(50) NOT NULL UNIQUE,
    display_name VARCHAR(100) NOT NULL,
    description TEXT,
    value_type VARCHAR(20) NOT NULL,
    default_config TEXT,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE qualification_rule_type (
    rule_type_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(50) NOT NULL UNIQUE,
    display_name VARCHAR(100) NOT NULL,
    description TEXT,
    value_type VARCHAR(20) NOT NULL,
    supported_operators TEXT,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE tier_pricing (
    pricing_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tier_id BIGINT NOT NULL,
    duration_id BIGINT NOT NULL,
    price DECIMAL(10,2) NOT NULL,
    currency VARCHAR(3) DEFAULT 'INR',
    discount_text VARCHAR(100),
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_pricing_tier FOREIGN KEY (tier_id) REFERENCES membership_tier(tier_id),
    CONSTRAINT fk_pricing_duration FOREIGN KEY (duration_id) REFERENCES membership_duration(duration_id),
    CONSTRAINT uk_tier_duration UNIQUE (tier_id, duration_id)
);

CREATE TABLE tier_benefit (
    tier_benefit_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tier_id BIGINT NOT NULL,
    benefit_type_id BIGINT NOT NULL,
    benefit_value VARCHAR(255) NOT NULL,
    config TEXT,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_benefit_tier FOREIGN KEY (tier_id) REFERENCES membership_tier(tier_id),
    CONSTRAINT fk_benefit_type FOREIGN KEY (benefit_type_id) REFERENCES benefit_type(benefit_type_id),
    CONSTRAINT uk_tier_benefit UNIQUE (tier_id, benefit_type_id)
);

CREATE TABLE tier_qualification_config (
    config_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tier_id BIGINT NOT NULL UNIQUE,
    rule_combination VARCHAR(10) DEFAULT 'OR',
    can_be_purchased BOOLEAN DEFAULT TRUE,
    evaluation_period INT DEFAULT 30,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_config_tier FOREIGN KEY (tier_id) REFERENCES membership_tier(tier_id)
);

CREATE TABLE tier_qualification_rule (
    rule_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tier_id BIGINT NOT NULL,
    rule_type_id BIGINT NOT NULL,
    rule_operator VARCHAR(10) NOT NULL,
    rule_value VARCHAR(255) NOT NULL,
    config TEXT,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_rule_tier FOREIGN KEY (tier_id) REFERENCES membership_tier(tier_id),
    CONSTRAINT fk_rule_type FOREIGN KEY (rule_type_id) REFERENCES qualification_rule_type(rule_type_id)
);

CREATE TABLE user_subscription (
    subscription_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    tier_id BIGINT NOT NULL,
    pricing_id BIGINT NOT NULL,
    status VARCHAR(20) NOT NULL,
    start_date DATE NOT NULL,
    expiry_date DATE NOT NULL,
    auto_renew BOOLEAN DEFAULT TRUE,
    upgrade_source VARCHAR(20),
    cancelled_at TIMESTAMP,
    cancellation_reason TEXT,
    version BIGINT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_sub_user FOREIGN KEY (user_id) REFERENCES app_user(user_id),
    CONSTRAINT fk_sub_tier FOREIGN KEY (tier_id) REFERENCES membership_tier(tier_id),
    CONSTRAINT fk_sub_pricing FOREIGN KEY (pricing_id) REFERENCES tier_pricing(pricing_id)
);

CREATE INDEX idx_user_status ON user_subscription(user_id, status);
CREATE INDEX idx_expiry ON user_subscription(expiry_date, status);

CREATE TABLE user_order_stats (
    stats_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    period_start DATE NOT NULL,
    period_end DATE NOT NULL,
    order_count INT DEFAULT 0,
    total_order_value DECIMAL(12,2) DEFAULT 0,
    last_order_date DATE,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_stats_user FOREIGN KEY (user_id) REFERENCES app_user(user_id),
    CONSTRAINT uk_user_period UNIQUE (user_id, period_start)
);

CREATE TABLE tier_eligibility (
    eligibility_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    tier_id BIGINT NOT NULL,
    source VARCHAR(20) NOT NULL,
    qualification_data TEXT,
    earned_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    expires_at TIMESTAMP,
    is_activated BOOLEAN DEFAULT FALSE,
    activated_at TIMESTAMP,
    CONSTRAINT fk_elig_user FOREIGN KEY (user_id) REFERENCES app_user(user_id),
    CONSTRAINT fk_elig_tier FOREIGN KEY (tier_id) REFERENCES membership_tier(tier_id)
);

CREATE INDEX idx_user_eligible ON tier_eligibility(user_id, is_activated);

CREATE TABLE subscription_audit_log (
    audit_id BIGINT AUTO_INCREMENT PRIMARY KEY,
    subscription_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    action VARCHAR(30) NOT NULL,
    from_tier_id BIGINT,
    to_tier_id BIGINT,
    from_pricing_id BIGINT,
    to_pricing_id BIGINT,
    action_source VARCHAR(20),
    prorated_amount DECIMAL(10,2),
    proration_type VARCHAR(10),
    metadata TEXT,
    idempotency_key VARCHAR(100) UNIQUE,
    performed_by VARCHAR(50),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_audit_sub FOREIGN KEY (subscription_id) REFERENCES user_subscription(subscription_id)
);

CREATE INDEX idx_subscription_history ON subscription_audit_log(subscription_id, created_at);
CREATE INDEX idx_user_history ON subscription_audit_log(user_id, created_at);