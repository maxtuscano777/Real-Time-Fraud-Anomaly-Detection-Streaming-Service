package com.fintech.fraud.rules.infrastructure.kafka;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fintech.fraud.rules.domain.model.RuleHit;
import com.fintech.fraud.rules.domain.model.RuleScoredTransaction;
import com.fintech.fraud.rules.domain.model.Severity;

import java.util.List;

public record RuleScoredEvent(
        @JsonProperty("transaction_id") String transactionId,
        @JsonProperty("account_id") String accountId,
        @JsonProperty("rule_score") double ruleScore,
        @JsonProperty("rule_hits") List<RuleHitEvent> ruleHits,
        @JsonProperty("evaluated_at") String evaluatedAt) {

    public record RuleHitEvent(
            @JsonProperty("rule_id") String ruleId,
            String severity,
            String message) {}

    static RuleScoredEvent from(RuleScoredTransaction scored) {
        List<RuleHitEvent> hits = scored.ruleHits().stream()
                .map(h -> new RuleHitEvent(h.ruleId(), h.severity().name(), h.message()))
                .toList();
        return new RuleScoredEvent(
                scored.transactionId(),
                scored.accountId(),
                scored.ruleScore(),
                hits,
                scored.evaluatedAt().toString());
    }

    static RuleScoredTransaction toDomain(RuleScoredEvent event) {
        List<RuleHit> hits = event.ruleHits().stream()
                .map(h -> new RuleHit(h.ruleId(), Severity.valueOf(h.severity()), h.message()))
                .toList();
        return new RuleScoredTransaction(
                event.transactionId(),
                event.accountId(),
                event.ruleScore(),
                hits,
                java.time.Instant.parse(event.evaluatedAt()));
    }
}
