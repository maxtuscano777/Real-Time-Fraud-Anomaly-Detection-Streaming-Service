package com.fintech.fraud.decision.infrastructure.persistence;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fintech.fraud.decision.infrastructure.kafka.ScoredTransactionEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Component
public class DecisionPersistenceHandler {

    private static final Logger log = LoggerFactory.getLogger(DecisionPersistenceHandler.class);

    private final FraudDecisionRepository repository;
    private final ObjectMapper objectMapper;

    public DecisionPersistenceHandler(FraudDecisionRepository repository, ObjectMapper objectMapper) {
        this.repository = repository;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public void persist(ScoredTransactionEvent event) {
        try {
            String hitsJson = objectMapper.writeValueAsString(event.ruleHits());
            String explanationJson = event.explanation() == null
                    ? null
                    : objectMapper.writeValueAsString(event.explanation());
            repository.save(new FraudDecisionEntity(
                    event.transactionId(),
                    event.accountId(),
                    event.ruleScore(),
                    event.mlScore(),
                    event.finalScore(),
                    event.decision(),
                    hitsJson,
                    explanationJson,
                    Instant.parse(event.decidedAt())));
        } catch (JsonProcessingException e) {
            log.error("Failed to persist decision for {}", event.transactionId(), e);
        }
    }
}
