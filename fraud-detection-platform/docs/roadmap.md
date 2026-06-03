# Future Roadmap

## Near term

- Schema Registry + Avro serialization
- HTTP transaction gateway
- Testcontainers end-to-end integration test in CI

## ML platform

- **Triton** model serving (`future/triton_client.py`)
- **Milvus** production vector store (`MilvusVectorStorePort`)
- **MLflow** model registry
- **PSI** drift monitoring and retraining pipeline

## Advanced models (stubs in `experimental/`)

- GraphSAGE for fraud rings
- Autoencoder anomaly detection
- Isolation Forest ensemble

## Operations

- Kubernetes manifests in `k8s/`
- OpenTelemetry tracing
- DLQ for failed joins
