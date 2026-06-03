package com.fintech.fraud.decision.interfaces.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "fraud")
public record FraudDecisionProperties(Kafka kafka, Decision decision) {

    public record Kafka(
            String ruleScoredTopic,
            String mlScoredTopic,
            String scoredTopic,
            String alertsTopic,
            int joinGraceSeconds) {}

    public record Decision(
            double ruleWeight,
            double mlWeight,
            double allowThreshold,
            double blockThreshold) {}
}
