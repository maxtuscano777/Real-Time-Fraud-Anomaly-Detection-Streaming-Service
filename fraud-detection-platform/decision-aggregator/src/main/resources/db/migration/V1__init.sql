CREATE TABLE IF NOT EXISTS fraud_decisions (
    transaction_id VARCHAR(64) PRIMARY KEY,
    account_id VARCHAR(64) NOT NULL,
    rule_score DOUBLE PRECISION NOT NULL,
    ml_score DOUBLE PRECISION NOT NULL,
    final_score DOUBLE PRECISION NOT NULL,
    decision VARCHAR(16) NOT NULL,
    rule_hits_json TEXT,
    explanation_json TEXT,
    decided_at TIMESTAMPTZ NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_fraud_decisions_account ON fraud_decisions(account_id);
CREATE INDEX IF NOT EXISTS idx_fraud_decisions_decided_at ON fraud_decisions(decided_at);
