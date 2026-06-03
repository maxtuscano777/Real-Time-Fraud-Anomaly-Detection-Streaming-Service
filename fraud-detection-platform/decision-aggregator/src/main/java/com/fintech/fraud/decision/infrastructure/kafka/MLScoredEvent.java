package com.fintech.fraud.decision.infrastructure.kafka;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Map;

public record MLScoredEvent(
        @JsonProperty("transaction_id") String transactionId,
        @JsonProperty("account_id") String accountId,
        @JsonProperty("ml_score") double mlScore,
        @JsonProperty("feature_vector") Map<String, Double> featureVector,
        Map<String, Object> explanation,
        @JsonProperty("scored_at") String scoredAt) {}
