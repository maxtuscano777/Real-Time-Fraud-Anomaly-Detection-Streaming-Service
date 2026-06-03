package com.fintech.fraud.decision.application;

import com.fintech.fraud.decision.domain.ScoringPolicy;
import com.fintech.fraud.decision.domain.model.Decision;
import com.fintech.fraud.decision.infrastructure.kafka.MLScoredEvent;
import com.fintech.fraud.decision.infrastructure.kafka.RuleScoredEvent;
import com.fintech.fraud.decision.infrastructure.kafka.ScoredTransactionEvent;

import java.time.Instant;

public class DecisionService {

    private final ScoringPolicy scoringPolicy;

    public DecisionService(ScoringPolicy scoringPolicy) {
        this.scoringPolicy = scoringPolicy;
    }

    public ScoredTransactionEvent aggregate(RuleScoredEvent rule, MLScoredEvent ml) {
        double finalScore = scoringPolicy.finalScore(rule.ruleScore(), ml.mlScore());
        Decision decision = scoringPolicy.decide(finalScore);
        return new ScoredTransactionEvent(
                rule.transactionId(),
                rule.accountId(),
                rule.ruleScore(),
                ml.mlScore(),
                finalScore,
                decision.name(),
                rule.ruleHits(),
                ml.explanation(),
                Instant.now().toString());
    }

    public boolean shouldAlert(ScoredTransactionEvent scored) {
        return Decision.BLOCK.name().equals(scored.decision())
                || Decision.REVIEW.name().equals(scored.decision());
    }
}
