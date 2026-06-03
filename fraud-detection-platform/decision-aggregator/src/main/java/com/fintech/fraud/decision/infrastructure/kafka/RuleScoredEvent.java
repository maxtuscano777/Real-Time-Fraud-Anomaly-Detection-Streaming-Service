package com.fintech.fraud.decision.infrastructure.kafka;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
import java.util.Map;

public record RuleScoredEvent(
        @JsonProperty("transaction_id") String transactionId,
        @JsonProperty("account_id") String accountId,
        @JsonProperty("rule_score") double ruleScore,
        @JsonProperty("rule_hits") List<Map<String, Object>> ruleHits,
        @JsonProperty("evaluated_at") String evaluatedAt) {}
