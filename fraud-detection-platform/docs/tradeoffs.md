# Tradeoffs

| Decision | Why | Cost |
|----------|-----|------|
| JSON on Kafka | Fast local dev, readable debugging | No schema enforcement until Registry |
| Redis velocity | Simple, testable, familiar to recruiters | Not as precise as pure Streams window |
| RandomForest | CPU-friendly, trains in CI | Less flashy than deep learning |
| ChromaDB | Single container explainability | Not production-scale vs Milvus |
| Stream join grace 5s | Tolerates ML lag | Late events may miss join |
| Monorepo | One clone tells full story | Larger CI matrix |
