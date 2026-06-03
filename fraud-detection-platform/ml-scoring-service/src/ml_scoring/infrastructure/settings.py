from pathlib import Path

from pydantic_settings import BaseSettings, SettingsConfigDict


class Settings(BaseSettings):
    model_config = SettingsConfigDict(env_file=".env", extra="ignore")

    kafka_bootstrap_servers: str = "localhost:9092"
    kafka_input_topic: str = "transactions.raw"
    kafka_output_topic: str = "transactions.ml_scored"
    kafka_group_id: str = "ml-scoring-service-v1"

    redis_host: str = "localhost"
    redis_port: int = 6379

    chroma_host: str = "localhost"
    chroma_port: int = 8000

    model_path: Path = Path("models/fraud_rf.joblib")
    data_path: Path = Path("data/sample_transactions.csv")

    @property
    def redis_url(self) -> str:
        return f"redis://{self.redis_host}:{self.redis_port}/0"
