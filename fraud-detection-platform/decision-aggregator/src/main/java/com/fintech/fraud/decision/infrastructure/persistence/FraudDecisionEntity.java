package com.fintech.fraud.decision.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "fraud_decisions")
public class FraudDecisionEntity {

    @Id
    @Column(name = "transaction_id")
    private String transactionId;

    @Column(name = "account_id", nullable = false)
    private String accountId;

    @Column(name = "rule_score", nullable = false)
    private double ruleScore;

    @Column(name = "ml_score", nullable = false)
    private double mlScore;

    @Column(name = "final_score", nullable = false)
    private double finalScore;

    @Column(nullable = false)
    private String decision;

    @Column(name = "rule_hits_json")
    private String ruleHitsJson;

    @Column(name = "explanation_json")
    private String explanationJson;

    @Column(name = "decided_at", nullable = false)
    private Instant decidedAt;

    protected FraudDecisionEntity() {}

    public FraudDecisionEntity(
            String transactionId,
            String accountId,
            double ruleScore,
            double mlScore,
            double finalScore,
            String decision,
            String ruleHitsJson,
            String explanationJson,
            Instant decidedAt) {
        this.transactionId = transactionId;
        this.accountId = accountId;
        this.ruleScore = ruleScore;
        this.mlScore = mlScore;
        this.finalScore = finalScore;
        this.decision = decision;
        this.ruleHitsJson = ruleHitsJson;
        this.explanationJson = explanationJson;
        this.decidedAt = decidedAt;
    }

    public String getTransactionId() {
        return transactionId;
    }
}
