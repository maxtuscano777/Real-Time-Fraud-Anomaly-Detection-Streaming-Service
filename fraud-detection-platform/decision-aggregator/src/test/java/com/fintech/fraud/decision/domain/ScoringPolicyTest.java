package com.fintech.fraud.decision.domain;

import com.fintech.fraud.decision.domain.model.Decision;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ScoringPolicyTest {

    private final ScoringPolicy policy = new ScoringPolicy(0.4, 0.6, 0.3, 0.7);

    @Test
    void finalScoreIsWeighted() {
        assertThat(policy.finalScore(1.0, 0.0)).isEqualTo(0.4);
        assertThat(policy.finalScore(0.0, 1.0)).isEqualTo(0.6);
    }

    @Test
    void decideAllowReviewBlock() {
        assertThat(policy.decide(0.1)).isEqualTo(Decision.ALLOW);
        assertThat(policy.decide(0.5)).isEqualTo(Decision.REVIEW);
        assertThat(policy.decide(0.9)).isEqualTo(Decision.BLOCK);
    }
}
