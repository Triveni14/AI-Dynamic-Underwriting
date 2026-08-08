-- Reference schema for the AI-Driven Dynamic Underwriting platform.
-- The Spring Boot backend auto-creates/updates these tables on startup
-- (spring.jpa.hibernate.ddl-auto=update), so running this file manually
-- is optional. It's provided so the schema is visible without starting
-- the app, and as a starting point if you switch ddl-auto to 'validate'
-- or 'none' for production.

CREATE DATABASE IF NOT EXISTS underwriting_db;
USE underwriting_db;

CREATE TABLE IF NOT EXISTS customers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    email VARCHAR(160) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    phone VARCHAR(30),
    role VARCHAR(20) NOT NULL DEFAULT 'CUSTOMER',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS loan_applications (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    application_code VARCHAR(20) NOT NULL UNIQUE,
    customer_id BIGINT NOT NULL,
    loan_amount DECIMAL(14,2) NOT NULL,
    monthly_income DECIMAL(14,2) NOT NULL,
    employment_status VARCHAR(30) NOT NULL,
    education VARCHAR(30) NOT NULL,
    work_experience DOUBLE NOT NULL,
    credit_score INT NULL,
    risk_score INT NOT NULL,
    decision VARCHAR(20) NOT NULL,
    decision_summary VARCHAR(500) NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_loan_customer FOREIGN KEY (customer_id) REFERENCES customers(id)
);

-- Itemized score breakdown, one row per contributing factor per application.
CREATE TABLE IF NOT EXISTS loan_application_risk_factors (
    loan_application_id BIGINT NOT NULL,
    position INT NOT NULL,
    name VARCHAR(255),
    delta INT NOT NULL,
    note VARCHAR(500),
    PRIMARY KEY (loan_application_id, position),
    CONSTRAINT fk_riskfactor_loan FOREIGN KEY (loan_application_id) REFERENCES loan_applications(id) ON DELETE CASCADE
);

-- Fraud detection flags, one row per flagged inconsistency per application.
CREATE TABLE IF NOT EXISTS loan_application_fraud_flags (
    loan_application_id BIGINT NOT NULL,
    position INT NOT NULL,
    flag VARCHAR(255),
    PRIMARY KEY (loan_application_id, position),
    CONSTRAINT fk_fraudflag_loan FOREIGN KEY (loan_application_id) REFERENCES loan_applications(id) ON DELETE CASCADE
);

CREATE INDEX idx_loan_applications_customer ON loan_applications(customer_id);
CREATE INDEX idx_loan_applications_decision ON loan_applications(decision);
