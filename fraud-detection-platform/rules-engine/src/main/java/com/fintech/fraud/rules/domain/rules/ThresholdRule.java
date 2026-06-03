package com.fintech.fraud.rules.domain.rules;

import com.fintech.fraud.rules.domain.model.RuleHit;
import com.fintech.fraud.rules.domain.model.Severity;
import com.fintech.fraud.rules.domain.model.Transaction;
import com.fintech.fraud.rules.domain.port.FraudRule;

import java.util.Optional;

public class ThresholdRule implements FraudRule {

    public static final String RULE_ID = "THRESHOLD";

    private final double amountThreshold;

    public ThresholdRule(double amountThreshold) {
        this.amountThreshold = amountThreshold;
    }

    @Override
    public String ruleId() {
        return RULE_ID;
    }

    @Override
    public Optional<RuleHit> evaluate(Transaction transaction) {
        if (transaction.amount() > amountThreshold) {
            return Optional.of(new RuleHit(
                    RULE_ID,
                    Severity.MEDIUM,
                    "Amount " + transaction.amount() + " exceeds threshold " + amountThreshold));
        }
        return Optional.empty();
    }
}
