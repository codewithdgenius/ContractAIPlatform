-- ============================================================
-- V1: Create all base tables
-- Order: roles → users → borrowers → mortgages → documents
--        → risk_analyses → contracts → payments
--        → notifications → audit_logs
-- ============================================================

-- 1. roles
CREATE TABLE IF NOT EXISTS roles (
    id          BIGSERIAL PRIMARY KEY,
    role_name   VARCHAR(255) NOT NULL UNIQUE,
    description TEXT
);

-- Seed default roles
INSERT INTO roles (role_name, description) VALUES
    ('ADMIN',        'System administrator with full access'),
    ('LOAN_OFFICER', 'Processes and approves mortgage applications'),
    ('BORROWER',     'Loan applicant'),
    ('AUDITOR',      'Read-only access to audit logs and reports')
ON CONFLICT (role_name) DO NOTHING;

-- 2. users
CREATE TABLE IF NOT EXISTS users (
    id            BIGSERIAL PRIMARY KEY,
    first_name    VARCHAR(255) NOT NULL,
    last_name     VARCHAR(255) NOT NULL,
    email         VARCHAR(255) NOT NULL UNIQUE,
    password      VARCHAR(255) NOT NULL,
    phone_number  VARCHAR(50)  NOT NULL,
    role_id       BIGINT       NOT NULL REFERENCES roles(id),
    is_active     BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at    TIMESTAMP    NOT NULL DEFAULT NOW(),
    last_login_at TIMESTAMP,
    updated_at    TIMESTAMP
);

-- 3. borrowers
CREATE TABLE IF NOT EXISTS borrowers (
    id                   BIGSERIAL PRIMARY KEY,
    full_name            VARCHAR(255)     NOT NULL,
    email                VARCHAR(255)     NOT NULL UNIQUE,
    phone_number         VARCHAR(50)      NOT NULL,
    ssn                  VARCHAR(20)      NOT NULL UNIQUE,
    date_of_birth        DATE             NOT NULL,
    address              VARCHAR(500)     NOT NULL,
    city                 VARCHAR(100)     NOT NULL,
    state                VARCHAR(100)     NOT NULL,
    zip_code             VARCHAR(20)      NOT NULL,
    credit_score         INTEGER          NOT NULL,
    monthly_income       DOUBLE PRECISION NOT NULL,
    total_debts          DOUBLE PRECISION,
    employment_status    VARCHAR(50)      NOT NULL,
    employer_name        VARCHAR(255),
    years_of_employment  INTEGER,
    created_at           TIMESTAMP        NOT NULL DEFAULT NOW(),
    updated_at           TIMESTAMP
);

-- 4. mortgages
CREATE TABLE IF NOT EXISTS mortgages (
    id                   BIGSERIAL PRIMARY KEY,
    loan_number          VARCHAR(255)     NOT NULL UNIQUE,
    borrower_id          BIGINT           NOT NULL REFERENCES borrowers(id),
    property_address     VARCHAR(500)     NOT NULL,
    property_city        VARCHAR(100)     NOT NULL,
    property_state       VARCHAR(100)     NOT NULL,
    property_zip_code    VARCHAR(20)      NOT NULL,
    property_value       DOUBLE PRECISION NOT NULL,
    loan_amount          DOUBLE PRECISION NOT NULL,
    down_payment_amount  DOUBLE PRECISION NOT NULL,
    interest_rate        DOUBLE PRECISION NOT NULL,
    loan_term_months     INTEGER          NOT NULL,
    loan_type            VARCHAR(50)      NOT NULL,
    status               VARCHAR(20)      NOT NULL DEFAULT 'PENDING',
    created_at           TIMESTAMP        NOT NULL DEFAULT NOW(),
    approved_at          TIMESTAMP,
    closed_at            TIMESTAMP,
    updated_at           TIMESTAMP
);

-- 5. documents
CREATE TABLE IF NOT EXISTS documents (
    id                   BIGSERIAL PRIMARY KEY,
    mortgage_id          BIGINT       NOT NULL REFERENCES mortgages(id),
    borrower_id          BIGINT       NOT NULL REFERENCES borrowers(id),
    file_name            VARCHAR(255) NOT NULL,
    file_type            VARCHAR(50)  NOT NULL,
    document_type        VARCHAR(100) NOT NULL,
    file_size            BIGINT       NOT NULL,
    s3_url               VARCHAR(1000),
    uploaded_by_user_id  BIGINT       NOT NULL REFERENCES users(id),
    uploaded_at          TIMESTAMP    NOT NULL DEFAULT NOW(),
    is_verified          BOOLEAN      NOT NULL DEFAULT FALSE,
    verified_at          TIMESTAMP,
    verified_by_user_id  BIGINT       REFERENCES users(id)
);

-- 6. risk_analyses
CREATE TABLE IF NOT EXISTS risk_analyses (
    id                          BIGSERIAL PRIMARY KEY,
    mortgage_id                 BIGINT           NOT NULL REFERENCES mortgages(id),
    risk_level                  VARCHAR(20)      NOT NULL,
    risk_score                  DOUBLE PRECISION NOT NULL,
    credit_risk_score           DOUBLE PRECISION NOT NULL,
    debt_to_income_ratio        DOUBLE PRECISION NOT NULL,
    employment_stability_score  DOUBLE PRECISION NOT NULL,
    risk_summary                TEXT,
    risk_factors                TEXT,
    recommended_action          VARCHAR(50),
    analyzed_by_user_id         BIGINT           REFERENCES users(id),
    created_at                  TIMESTAMP        NOT NULL DEFAULT NOW(),
    updated_at                  TIMESTAMP
);

-- 7. contracts
CREATE TABLE IF NOT EXISTS contracts (
    id                   BIGSERIAL PRIMARY KEY,
    mortgage_id          BIGINT       NOT NULL REFERENCES mortgages(id),
    contract_number      VARCHAR(255) NOT NULL UNIQUE,
    version              INTEGER      NOT NULL DEFAULT 1,
    status               VARCHAR(20)  NOT NULL DEFAULT 'DRAFT',
    contract_content     TEXT         NOT NULL,
    s3_url               VARCHAR(1000),
    generated_by_user_id BIGINT       NOT NULL REFERENCES users(id),
    generated_at         TIMESTAMP    NOT NULL DEFAULT NOW(),
    signed_at            TIMESTAMP,
    borrower_signature   VARCHAR(500),
    lender_signature     VARCHAR(500),
    effective_date       DATE,
    expiry_date          DATE,
    updated_at           TIMESTAMP
);

-- 8. payments
CREATE TABLE IF NOT EXISTS payments (
    id                    BIGSERIAL PRIMARY KEY,
    mortgage_id           BIGINT           NOT NULL REFERENCES mortgages(id),
    payment_number        INTEGER          NOT NULL,
    due_date              DATE             NOT NULL,
    paid_date             DATE,
    principal_amount      DOUBLE PRECISION NOT NULL,
    interest_amount       DOUBLE PRECISION NOT NULL,
    total_payment_amount  DOUBLE PRECISION NOT NULL,
    late_fee_amount       DOUBLE PRECISION,
    penalty_amount        DOUBLE PRECISION,
    status                VARCHAR(20)      NOT NULL DEFAULT 'SCHEDULED',
    payment_method        VARCHAR(50),
    transaction_reference VARCHAR(255),
    created_at            TIMESTAMP        NOT NULL DEFAULT NOW(),
    updated_at            TIMESTAMP
);

-- 9. notifications
CREATE TABLE IF NOT EXISTS notifications (
    id                BIGSERIAL PRIMARY KEY,
    user_id           BIGINT      NOT NULL REFERENCES users(id),
    subject           VARCHAR(500) NOT NULL,
    message           TEXT         NOT NULL,
    notification_type VARCHAR(50)  NOT NULL,
    status            VARCHAR(20)  NOT NULL DEFAULT 'PENDING',
    recipient_email   VARCHAR(255),
    recipient_phone   VARCHAR(50),
    retry_attempts    INTEGER      NOT NULL DEFAULT 0,
    failure_reason    TEXT,
    created_at        TIMESTAMP    NOT NULL DEFAULT NOW(),
    sent_at           TIMESTAMP,
    read_at           TIMESTAMP,
    updated_at        TIMESTAMP
);

-- 10. audit_logs
CREATE TABLE IF NOT EXISTS audit_logs (
    id                  BIGSERIAL PRIMARY KEY,
    user_id             BIGINT       NOT NULL REFERENCES users(id),
    action              VARCHAR(50)  NOT NULL,
    entity_type         VARCHAR(100) NOT NULL,
    entity_id           BIGINT       NOT NULL,
    changes_description TEXT,
    old_values          TEXT,
    new_values          TEXT,
    ip_address          VARCHAR(50),
    user_agent          TEXT,
    timestamp           TIMESTAMP    NOT NULL DEFAULT NOW()
);
