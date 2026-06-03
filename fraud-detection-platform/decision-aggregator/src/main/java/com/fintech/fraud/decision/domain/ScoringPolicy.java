package com.fintech.fraud.decision.domain;

import com.fintech.fraud.decision.domain.model.Decision;

public class ScoringPolicy {

    private final double ruleWeight;
    private final double mlWeight;
    private final double allowThreshold;
    private final double blockThreshold;

    public ScoringPolicy(double ruleWeight, double mlWeight, double allowThreshold, double blockThreshold) {
        this.ruleWeight = ruleWeight;
        this.mlWeight = mlWeight;
        this.allowThreshold = allowThreshold;
        this.blockThreshold = blockThreshold;
    }

    public double finalScore(double ruleScore, double mlScore) {
        return ruleWeight * ruleScore + mlWeight * mlScore;
    }

    public Decision decide(double finalScore) {
        if (finalScore < allowThreshold) {
            return Decision.ALLOW;
        }
        if (finalScore > blockThreshold) {
            return Decision.BLOCK;
        }
        return Decision.REVIEW;
    }
}
