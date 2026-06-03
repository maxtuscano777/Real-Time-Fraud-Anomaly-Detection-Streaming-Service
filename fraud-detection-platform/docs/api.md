# API Documentation

## ML Scoring Service (8083)

### `GET /health`

Returns `{"status": "UP"}`.

### `GET /metrics`

Prometheus metrics (prometheus-client ASGI).

### `POST /score`

Request body: `TransactionEvent` (see `shared/schemas/transaction.json`).

Response: `MLScoredTransaction` with `ml_score`, `feature_vector`, `explanation`.

## Rules Engine (8081)

Actuator: `/actuator/health`, `/actuator/prometheus`.

## Decision Aggregator (8082)

Actuator: `/actuator/health`, `/actuator/prometheus`.

Kafka is the primary integration surface for all services.
