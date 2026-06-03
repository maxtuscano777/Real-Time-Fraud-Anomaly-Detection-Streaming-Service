# Event Flow

1. Producer writes `TransactionEvent` to `transactions.raw` (key = `transaction_id`)
2. **rules-engine** consumes, evaluates rules → `transactions.rule_scored`
3. **ml-scoring-service** consumes same topic → `transactions.ml_scored`
4. **decision-aggregator** joins both streams → `transactions.scored` + `alerts.fraud`
5. PostgreSQL stores final decisions for audit

## Topics

| Topic | Producer | Consumer |
|-------|----------|----------|
| transactions.raw | scripts | rules-engine, ml-scoring |
| transactions.rule_scored | rules-engine | decision-aggregator |
| transactions.ml_scored | ml-scoring | decision-aggregator |
| transactions.scored | decision-aggregator | analytics |
| alerts.fraud | decision-aggregator | alerting stub |
