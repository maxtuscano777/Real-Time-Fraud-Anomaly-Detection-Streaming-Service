package com.fintech.fraud.decision.infrastructure.kafka;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
import java.util.Map;

public record ScoredTransactionEvent(
        @JsonProperty("transaction_id") String transactionId,
        @JsonProperty("account_id") String accountId,
        @JsonProperty("rule_score") double ruleScore,
        @JsonProperty("ml_score") double mlScore,
        @JsonProperty("final_score") double finalScore,
        String decision,
        @JsonProperty("rule_hits") List<Map<String, Object>> ruleHits,
        Map<String, Object> explanation,
        @JsonProperty("decided_at") String decidedAt) {}
