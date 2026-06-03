# Enterprise Real-Time Fraud Detection Platform

Production-style portfolio system for real-time financial fraud detection. Combines **rule-based scoring**, **ML inference**, **explainability**, and **event-driven microservices** on Kafka.

## Architecture

```mermaid
flowchart LR
  RAW[transactions.raw] --> RE[rules-engine]
  RAW --> ML[ml-scoring-service]
  RE --> RS[transactions.rule_scored]
  ML --> MS[transactions.ml_scored]
  RS --> DA[decision-aggregator]
  MS --> DA
  DA --> SC[transactions.scored]
  DA --> AL[alerts.fraud]
  RE --> Redis[(Redis)]
  ML --> Redis
  ML --> Chroma[(ChromaDB)]
  DA --> PG[(PostgreSQL)]
```

## Services

| Service | Stack | Port |
|---------|-------|------|
| rules-engine | Java 21, Spring Boot 3, Kafka Streams | 8081 |
| ml-scoring-service | Python 3.11, FastAPI, scikit-learn | 8083 |
| decision-aggregator | Java 21, Kafka Streams, PostgreSQL | 8082 |

## Decision logic

```
final_score = 0.4 * rule_score + 0.6 * ml_score

< 0.30  → ALLOW
0.30–0.70 → REVIEW
> 0.70  → BLOCK
```

## Quick start

```bash
cd fraud-detection-platform
docker compose up --build
```

Wait for all services to be healthy, then produce sample events:

```bash
pip install confluent-kafka
python scripts/produce-sample-transactions.py localhost:9092
```

Verify:

- Kafka UI / `kafka-console-consumer` on `transactions.scored`
- `curl http://localhost:8083/health`
- PostgreSQL: `SELECT * FROM fraud_decisions;`

## Local development

**Java**

```bash
mvn verify
```

**Python**

```bash
cd ml-scoring-service
pip install -r requirements.txt
PYTHONPATH=src python scripts/train_sample_model.py
PYTHONPATH=src pytest tests --cov=ml_scoring
```

## Repository layout

```
rules-engine/          # Kafka Streams rules
ml-scoring-service/    # FastAPI + ML + explainability
decision-aggregator/   # Join + decision + persistence
shared/schemas/        # JSON contracts
future/                # Stubs (Triton, Milvus, …)
docs/                  # Deep-dive documentation
```

## Documentation

- [Architecture](docs/architecture.md)
- [Event flow](docs/event-flow.md)
- [API](docs/api.md)
- [Local setup](docs/local-setup.md)
- [Roadmap](docs/roadmap.md)
- [Tradeoffs](docs/tradeoffs.md)

## CI

GitHub Actions: Java build/test, Python lint/test/coverage, Docker build verification.

## License

MIT — portfolio use.
