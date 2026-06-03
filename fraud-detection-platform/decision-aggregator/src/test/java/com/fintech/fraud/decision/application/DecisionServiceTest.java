package com.fintech.fraud.decision.application;

import com.fintech.fraud.decision.domain.ScoringPolicy;
import com.fintech.fraud.decision.infrastructure.kafka.MLScoredEvent;
import com.fintech.fraud.decision.infrastructure.kafka.RuleScoredEvent;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class DecisionServiceTest {

    private final DecisionService service = new DecisionService(new ScoringPolicy(0.4, 0.6, 0.3, 0.7));

    @Test
    void aggregateComputesFinalScoreAndDecision() {
        var rule = new RuleScoredEvent("tx-1", "acc-1", 0.75, List.of(), "2025-01-01T00:00:00Z");
        var ml = new MLScoredEvent("tx-1", "acc-1", 0.75, Map.of(), Map.of(), "2025-01-01T00:00:00Z");
        var scored = service.aggregate(rule, ml);
        assertThat(scored.finalScore()).isEqualTo(0.75);
        assertThat(scored.decision()).isEqualTo("BLOCK");
    }

    @Test
    void shouldAlertForReviewAndBlock() {
        var allow = new com.fintech.fraud.decision.infrastructure.kafka.ScoredTransactionEvent(
                "t", "a", 0, 0, 0.1, "ALLOW", List.of(), Map.of(), "now");
        var review = new com.fintech.fraud.decision.infrastructure.kafka.ScoredTransactionEvent(
                "t", "a", 0, 0, 0.5, "REVIEW", List.of(), Map.of(), "now");
        assertThat(service.shouldAlert(allow)).isFalse();
        assertThat(service.shouldAlert(review)).isTrue();
    }
}
