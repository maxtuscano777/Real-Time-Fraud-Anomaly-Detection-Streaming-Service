package com.fintech.fraud.decision.infrastructure.kafka;

import com.fasterxml.jackson.annotation.JsonProperty;

public record FraudAlertEvent(
        @JsonProperty("transaction_id") String transactionId,
        @JsonProperty("account_id") String accountId,
        @JsonProperty("final_score") double finalScore,
        String decision,
        @JsonProperty("alert_reason") String alertReason,
        @JsonProperty("decided_at") String decidedAt) {

    static FraudAlertEvent from(ScoredTransactionEvent scored) {
        return new FraudAlertEvent(
                scored.transactionId(),
                scored.accountId(),
                scored.finalScore(),
                scored.decision(),
                "Fraud decision: " + scored.decision(),
                scored.decidedAt());
    }
}
