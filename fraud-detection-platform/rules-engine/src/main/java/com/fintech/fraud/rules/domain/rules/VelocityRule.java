package com.fintech.fraud.rules.domain.rules;

import com.fintech.fraud.rules.domain.model.RuleHit;
import com.fintech.fraud.rules.domain.model.Severity;
import com.fintech.fraud.rules.domain.model.Transaction;
import com.fintech.fraud.rules.domain.port.FraudRule;
import com.fintech.fraud.rules.domain.port.VelocityStore;

import java.util.Optional;

public class VelocityRule implements FraudRule {

    public static final String RULE_ID = "VELOCITY";

    private final VelocityStore velocityStore;
    private final int windowSeconds;
    private final int maxTransactions;

    public VelocityRule(VelocityStore velocityStore, int windowSeconds, int maxTransactions) {
        this.velocityStore = velocityStore;
        this.windowSeconds = windowSeconds;
        this.maxTransactions = maxTransactions;
    }

    @Override
    public String ruleId() {
        return RULE_ID;
    }

    @Override
    public Optional<RuleHit> evaluate(Transaction transaction) {
        long count = velocityStore.incrementAndGet(transaction.accountId(), windowSeconds);
        if (count > maxTransactions) {
            return Optional.of(new RuleHit(
                    RULE_ID,
                    Severity.HIGH,
                    "Account exceeded velocity limit: " + count + " txs in " + windowSeconds + "s"));
        }
        return Optional.empty();
    }
}
