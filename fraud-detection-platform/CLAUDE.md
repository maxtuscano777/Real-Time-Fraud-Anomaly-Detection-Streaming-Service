# CLAUDE.md

## Project Overview

Enterprise Real-Time Fraud Detection Platform — event-driven fintech fraud pipeline with rules engine (Java/Kafka Streams), ML scoring (Python/FastAPI), and decision aggregator. Runnable via Docker Compose.

## Architecture Principles

- **Clean Architecture**: `domain` → `application` → `infrastructure` → `interfaces`
- **DDD**: Transaction, RuleHit, FraudDecision aggregates; ports for Redis, Kafka, vector search
- **Contract-first events**: `shared/schemas/` JSON; Avro in `shared/avro/`
- **MVP+**: Real rules + RF model + Chroma explainability; enterprise pieces stubbed in `future/`

## Commands

```bash
# Full stack
docker compose up --build

# Java tests
mvn verify

# Python tests
cd ml-scoring-service && PYTHONPATH=src pytest tests --cov=ml_scoring

# Sample traffic
python scripts/produce-sample-transactions.py localhost:9092
```

## Repository Layout

| Path | Purpose |
|------|---------|
| `rules-engine/` | Velocity, blocklist, threshold, geography rules |
| `ml-scoring-service/` | Feature builder, Redis cache, RF model, Chroma NN |
| `decision-aggregator/` | Join, weighted score, ALLOW/REVIEW/BLOCK |
| `shared/` | Schemas and Avro |
| `future/` | Triton, Milvus, GraphSAGE stubs |
| `scripts/` | Seed and demo producers |

## Coding Standards

- Java 21, Spring Boot 3, constructor injection, records for immutable DTOs
- Python 3.11, Pydantic v2, type hints, ruff lint
- Kafka keys = `transaction_id`; JSON snake_case on wire
- Structured JSON logs; trace_id = transaction_id
- No secrets in repo; use env vars in Compose

## Testing Standards

- JUnit 5 + AssertJ; TopologyTestDriver for Kafka Streams
- Pytest unit tests; target 75–80% coverage on domain/application
- `mvn verify` and `pytest --cov` must pass before merge

## Future Expansion Notes

- Swap Chroma → Milvus via `VectorSearchPort`
- Model serving via Triton (`future/`)
- Schema Registry + Avro on wire
- k8s manifests in `k8s/` (placeholder)
- MLflow, PSI drift, GraphSAGE in `experimental/`
