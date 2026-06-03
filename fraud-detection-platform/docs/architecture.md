# Architecture

## Layers

Each service follows Clean Architecture:

1. **domain** — business rules, entities, port interfaces
2. **application** — use cases (evaluate, score, aggregate)
3. **infrastructure** — Kafka, Redis, JPA, Chroma, model files
4. **interfaces** — Spring config, FastAPI, health, metrics

## Rules engine

`RuleEvaluationService` runs four rules in sequence:

- **VelocityRule** — Redis sliding window counter per account
- **BlocklistRule** — Redis sets for accounts and IPs
- **ThresholdRule** — configurable amount limit
- **GeographyRule** — issuer vs card country mismatch

`rule_score` = min(1, sum of severity weights).

## ML scoring

`FeatureBuilder` enriches transactions from `RedisEntityCache`. `SimpleFraudModel` (RandomForest) outputs fraud probability. `ChromaExplainability` returns nearest historical cases.

## Decision aggregator

Stream-stream join on `transaction_id` with 5s grace. Persists to `fraud_decisions`. Publishes alerts for REVIEW and BLOCK.
