package com.fintech.fraud.rules.application;

import com.fintech.fraud.rules.domain.model.RuleHit;
import com.fintech.fraud.rules.domain.model.RuleScoredTransaction;
import com.fintech.fraud.rules.domain.model.Transaction;
import com.fintech.fraud.rules.domain.port.FraudRule;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class RuleEvaluationService {

    private final List<FraudRule> rules;

    public RuleEvaluationService(List<FraudRule> rules) {
        this.rules = List.copyOf(rules);
    }

    public RuleScoredTransaction evaluate(Transaction transaction) {
        List<RuleHit> hits = new ArrayList<>();
        for (FraudRule rule : rules) {
            rule.evaluate(transaction).ifPresent(hits::add);
        }
        double score = computeScore(hits);
        return new RuleScoredTransaction(
                transaction.transactionId(),
                transaction.accountId(),
                score,
                hits,
                Instant.now());
    }

    static double computeScore(List<RuleHit> hits) {
        if (hits.isEmpty()) {
            return 0.0;
        }
        double sum = hits.stream().mapToDouble(h -> h.severity().weight()).sum();
        return Math.min(1.0, sum);
    }
}
