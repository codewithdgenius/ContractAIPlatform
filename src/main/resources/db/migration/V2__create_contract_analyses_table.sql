-- ============================================================
-- V2: Create contract_analyses table (AI layer)
-- Depends on: contracts (V1)
-- ============================================================

CREATE TABLE IF NOT EXISTS contract_analyses (
    id                             BIGSERIAL PRIMARY KEY,
    contract_id                    BIGINT           NOT NULL UNIQUE REFERENCES contracts(id),

    -- Ingestion / Contract Profile
    summary                        TEXT,
    parties                        TEXT,
    obligations                    TEXT,
    financial_terms                TEXT,
    termination_rules              TEXT,
    important_dates                TEXT,

    -- Risk Analysis
    overall_risk_level             VARCHAR(20)      NOT NULL DEFAULT 'LOW',
    risk_score                     DOUBLE PRECISION NOT NULL DEFAULT 0.0,
    risk_factors                   TEXT,
    clause_risks                   TEXT,

    -- Structured Data Extraction
    contract_start_date            DATE,
    contract_end_date              DATE,
    renewal_type                   VARCHAR(100),
    payment_amount                 DOUBLE PRECISION,
    currency                       VARCHAR(10),
    termination_notice_period_days INTEGER,
    jurisdiction                   VARCHAR(200),
    governing_law                  VARCHAR(200),

    -- Vector Retrieval
    contract_chunks                TEXT,
    chunk_embeddings               TEXT,

    -- Metadata
    analysis_completed             BOOLEAN   NOT NULL DEFAULT FALSE,
    analyzed_at                    TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at                     TIMESTAMP
);
