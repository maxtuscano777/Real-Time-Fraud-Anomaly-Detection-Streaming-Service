package com.fintech.fraud.rules.application;

import com.fintech.fraud.rules.domain.model.RuleHit;
import com.fintech.fraud.rules.domain.model.Severity;
import com.fintech.fraud.rules.domain.model.Transaction;
import com.fintech.fraud.rules.domain.port.FraudRule;
import com.fintech.fraud.rules.domain.rules.GeographyRule;
import com.fintech.fraud.rules.domain.rules.ThresholdRule;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class RuleEvaluationServiceTest {

    @Test
    void computeScore_capsAtOne() {
        var hits = List.of(
                new RuleHit("A", Severity.HIGH, "a"),
                new RuleHit("B", Severity.CRITICAL, "b"));
        assertThat(RuleEvaluationService.computeScore(hits)).isEqualTo(1.0);
    }

    @Test
    void evaluateAggregatesRuleHits() {
        FraudRule alwaysHit = new FraudRule() {
            @Override
            public String ruleId() {
                return "TEST";
            }

            @Override
            public Optional<RuleHit> evaluate(Transaction transaction) {
                return Optional.of(new RuleHit("TEST", Severity.LOW, "hit"));
            }
        };
        var service = new RuleEvaluationService(List.of(alwaysHit, new GeographyRule()));
        var tx = sampleTx("US", "US");
        var result = service.evaluate(tx);
        assertThat(result.ruleHits()).hasSize(1);
        assertThat(result.ruleScore()).isEqualTo(0.25);
    }

    @Test
    void geographyRuleFlagsMismatch() {
        var service = new RuleEvaluationService(List.of(new GeographyRule()));
        var result = service.evaluate(sampleTx("US", "GB"));
        assertThat(result.ruleHits()).extracting(RuleHit::ruleId).contains("GEOGRAPHY");
    }

    @Test
    void thresholdRuleFlagsHighAmount() {
        var service = new RuleEvaluationService(List.of(new ThresholdRule(100.0)));
        var tx = new Transaction(
                "t1", "a1", 500.0, "USD", Instant.now(), "retail", "US", "US", "1.2.3.4");
        var result = service.evaluate(tx);
        assertThat(result.ruleHits()).extracting(RuleHit::ruleId).contains("THRESHOLD");
    }

    private static Transaction sampleTx(String issuer, String card) {
        return new Transaction(
                "tx-1", "acc-1", 50.0, "USD", Instant.parse("2025-01-01T12:00:00Z"),
                "retail", issuer, card, "10.0.0.1");
    }
}
