package com.fintech.fraud.rules.domain.rules;

import com.fintech.fraud.rules.domain.model.Transaction;
import com.fintech.fraud.rules.domain.port.VelocityStore;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class VelocityRuleTest {

    @Test
    void triggersWhenCountExceedsMax() {
        VelocityStore store = (accountId, windowSeconds) -> 11L;
        var rule = new VelocityRule(store, 300, 10);
        var hit = rule.evaluate(sample());
        assertThat(hit).isPresent();
        assertThat(hit.get().ruleId()).isEqualTo("VELOCITY");
    }

    @Test
    void noHitUnderLimit() {
        VelocityStore store = (accountId, windowSeconds) -> 3L;
        var rule = new VelocityRule(store, 300, 10);
        assertThat(rule.evaluate(sample())).isEmpty();
    }

    private static Transaction sample() {
        return new Transaction(
                "t1", "a1", 10.0, "USD", Instant.now(), "retail", "US", "US", "1.1.1.1");
    }
}
