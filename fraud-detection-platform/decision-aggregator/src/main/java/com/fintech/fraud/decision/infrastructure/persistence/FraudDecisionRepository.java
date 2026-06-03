package com.fintech.fraud.decision.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

public interface FraudDecisionRepository extends JpaRepository<FraudDecisionEntity, String> {}
