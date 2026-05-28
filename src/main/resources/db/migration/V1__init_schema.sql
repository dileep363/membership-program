CREATE TABLE membership_plan (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    duration_days INT NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE membership_tier (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    level INT NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE plan_tier_pricing (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    plan_id BIGINT NOT NULL,
    tier_id BIGINT NOT NULL,
    price DECIMAL(10,2) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT fk_pricing_plan FOREIGN KEY (plan_id) REFERENCES membership_plan(id),
    CONSTRAINT fk_pricing_tier FOREIGN KEY (tier_id) REFERENCES membership_tier(id),
    CONSTRAINT uq_plan_tier UNIQUE (plan_id, tier_id)
);

CREATE TABLE tier_criteria_config (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tier_id BIGINT NOT NULL,
    criteria_type VARCHAR(20) NOT NULL,
    operator VARCHAR(5) NOT NULL,
    threshold_value DECIMAL(10,2),
    window_days INT NOT NULL DEFAULT 30,
    cohort_id VARCHAR(100),
    CONSTRAINT fk_criteria_tier FOREIGN KEY (tier_id) REFERENCES membership_tier(id)
);

CREATE TABLE tier_benefit_config (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tier_id BIGINT NOT NULL,
    benefit_type VARCHAR(30) NOT NULL,
    value DECIMAL(10,2),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT fk_benefit_tier FOREIGN KEY (tier_id) REFERENCES membership_tier(id)
);

CREATE TABLE subscription (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    plan_id BIGINT NOT NULL,
    tier_id BIGINT NOT NULL,
    status VARCHAR(20) NOT NULL,
    start_date TIMESTAMP NOT NULL,
    end_date TIMESTAMP NOT NULL,
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_sub_plan FOREIGN KEY (plan_id) REFERENCES membership_plan(id),
    CONSTRAINT fk_sub_tier FOREIGN KEY (tier_id) REFERENCES membership_tier(id)
);

CREATE TABLE user_order_summary (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE,
    order_count INT NOT NULL DEFAULT 0,
    total_order_value DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    window_start_date DATE NOT NULL,
    cohort_id VARCHAR(100),
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
