# Local Setup

## Prerequisites

- Docker Desktop 4.x+
- Java 21 + Maven 3.9 (optional, for local Java dev)
- Python 3.11+ (optional, for local ML dev)

## Docker Compose

```bash
docker compose up --build
```

Services start in order: Zookeeper → Kafka → Postgres/Redis/Chroma → topic init → seeds → apps.

## Produce test traffic

```bash
pip install confluent-kafka
python scripts/produce-sample-transactions.py localhost:9092
```

## Inspect results

```bash
docker compose exec postgres psql -U fraud -d fraud -c "SELECT transaction_id, decision, final_score FROM fraud_decisions;"
```

## Run without Docker (advanced)

Start infra only: `docker compose up kafka redis postgres chroma`

Export env vars for each service per `application.yml` / `Settings`.
