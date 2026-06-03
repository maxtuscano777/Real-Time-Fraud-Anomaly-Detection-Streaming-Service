package com.fintech.fraud.rules.domain.port;

import com.fintech.fraud.rules.domain.model.RuleHit;
import com.fintech.fraud.rules.domain.model.Transaction;

import java.util.Optional;

public interface FraudRule {
    String ruleId();

    Optional<RuleHit> evaluate(Transaction transaction);
}
