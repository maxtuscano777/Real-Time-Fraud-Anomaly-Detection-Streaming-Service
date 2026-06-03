package com.fintech.fraud.rules.domain.model;

import java.time.Instant;
import java.util.List;

public record RuleScoredTransaction(
        String transactionId,
        String accountId,
        double ruleScore,
        List<RuleHit> ruleHits,
        Instant evaluatedAt) {}
