# Shared Events

Kafka topic contracts for the fraud detection platform.

| Topic | Schema |
|-------|--------|
| `transactions.raw` | `shared/schemas/transaction.json` |
| `transactions.rule_scored` | `shared/schemas/rule-scored-transaction.json` |
| `transactions.ml_scored` | `shared/schemas/ml-scored-transaction.json` |
| `transactions.scored` | `shared/schemas/scored-transaction.json` |
| `alerts.fraud` | Same as scored + `alert_reason` |

Avro equivalents live in `shared/avro/` for future Schema Registry adoption.
