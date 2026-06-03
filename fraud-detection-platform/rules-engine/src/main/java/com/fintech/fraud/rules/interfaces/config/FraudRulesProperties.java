package com.fintech.fraud.rules.interfaces.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "fraud")
public record FraudRulesProperties(Kafka kafka, Rules rules) {

    public record Kafka(String bootstrapServers, String applicationId, String inputTopic, String outputTopic) {}

    public record Rules(Velocity velocity, Threshold threshold) {}

    public record Velocity(int windowSeconds, int maxTransactions) {}

    public record Threshold(double amount) {}
}
