import json
import logging
import threading
from datetime import datetime

from confluent_kafka import Consumer, Producer

from ml_scoring.application.feature_builder import FeatureBuilder
from ml_scoring.application.scoring_service import ScoringService
from ml_scoring.domain.models import TransactionEvent
from ml_scoring.infrastructure.settings import Settings

logger = logging.getLogger(__name__)


class TransactionConsumer:
    def __init__(self, settings: Settings, scoring_service: ScoringService, entity_cache):
        self._settings = settings
        self._scoring = scoring_service
        self._cache = entity_cache
        self._running = False
        self._thread: threading.Thread | None = None

    def start(self) -> None:
        if self._running:
            return
        self._running = True
        self._thread = threading.Thread(target=self._run, daemon=True)
        self._thread.start()

    def stop(self) -> None:
        self._running = False
        if self._thread:
            self._thread.join(timeout=5)

    def _run(self) -> None:
        consumer = Consumer(
            {
                "bootstrap.servers": self._settings.kafka_bootstrap_servers,
                "group.id": self._settings.kafka_group_id,
                "auto.offset.reset": "earliest",
            }
        )
        producer = Producer({"bootstrap.servers": self._settings.kafka_bootstrap_servers})
        consumer.subscribe([self._settings.kafka_input_topic])
        logger.info("ML consumer started on %s", self._settings.kafka_input_topic)

        while self._running:
            msg = consumer.poll(1.0)
            if msg is None:
                continue
            if msg.error():
                logger.error("Kafka error: %s", msg.error())
                continue
            try:
                payload = json.loads(msg.value().decode("utf-8"))
                if isinstance(payload.get("timestamp"), str):
                    payload["timestamp"] = datetime.fromisoformat(
                        payload["timestamp"].replace("Z", "+00:00")
                    )
                transaction = TransactionEvent(**payload)
                self._cache.increment_tx_count(transaction.account_id)
                scored = self._scoring.score(transaction)
                out = json.dumps(scored.to_kafka_dict()).encode("utf-8")
                producer.produce(
                    self._settings.kafka_output_topic,
                    key=scored.transaction_id.encode("utf-8"),
                    value=out,
                )
                producer.poll(0)
            except Exception:
                logger.exception("Failed to score message")

        consumer.close()
