import logging
from contextlib import asynccontextmanager
from datetime import datetime, timezone
from pathlib import Path

import redis
from fastapi import FastAPI
from prometheus_client import make_asgi_app

from ml_scoring.application.feature_builder import FeatureBuilder
from ml_scoring.application.scoring_service import ScoringService
from ml_scoring.domain.models import TransactionEvent
from ml_scoring.infrastructure.chroma_explainability import ChromaExplainability
from ml_scoring.infrastructure.redis_entity_cache import RedisEntityCache
from ml_scoring.infrastructure.settings import Settings
from ml_scoring.infrastructure.simple_fraud_model import SimpleFraudModel, train_and_save
from ml_scoring.interfaces.consumer import TransactionConsumer

logging.basicConfig(
    level=logging.INFO,
    format='{"service":"ml-scoring-service","level":"%(levelname)s","msg":"%(message)s"}',
)
logger = logging.getLogger(__name__)

consumer: TransactionConsumer | None = None


def _ensure_model(settings: Settings) -> SimpleFraudModel:
    if not settings.model_path.exists():
        logger.info("Training model from %s", settings.data_path)
        train_and_save(settings.data_path, settings.model_path)
    return SimpleFraudModel.load(settings.model_path)


def _build_scoring_service(settings: Settings) -> tuple[ScoringService, RedisEntityCache]:
    redis_client = redis.Redis(host=settings.redis_host, port=settings.redis_port, decode_responses=True)
    entity_cache = RedisEntityCache(redis_client)
    model = _ensure_model(settings)
    chroma = ChromaExplainability(settings.chroma_host, settings.chroma_port)
    features = FeatureBuilder(entity_cache)
    service = ScoringService(features, model, chroma)
    return service, entity_cache


@asynccontextmanager
async def lifespan(app: FastAPI):
    global consumer
    settings = Settings()
    service, cache = _build_scoring_service(settings)
    consumer = TransactionConsumer(settings, service, cache)
    consumer.start()
    app.state.scoring_service = service
    yield
    if consumer:
        consumer.stop()


app = FastAPI(title="ML Scoring Service", version="1.0.0", lifespan=lifespan)
app.mount("/metrics", make_asgi_app())


@app.get("/health")
def health() -> dict[str, str]:
    return {"status": "UP"}


@app.post("/score")
def score_transaction(transaction: TransactionEvent) -> dict:
    service: ScoringService = app.state.scoring_service
    result = service.score(transaction)
    return result.to_kafka_dict()


def main() -> None:
    import uvicorn

    uvicorn.run("ml_scoring.interfaces.api:app", host="0.0.0.0", port=8083, reload=False)
