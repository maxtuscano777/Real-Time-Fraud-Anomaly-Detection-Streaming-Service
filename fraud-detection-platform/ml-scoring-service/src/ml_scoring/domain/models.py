from datetime import datetime
from typing import Any

from pydantic import BaseModel, Field


class TransactionEvent(BaseModel):
    transaction_id: str
    account_id: str
    amount: float
    currency: str
    timestamp: datetime
    merchant_category: str
    issuer_country: str
    card_country: str
    ip_address: str


class SimilarCase(BaseModel):
    case_id: str
    similarity: float
    label: str


class Explanation(BaseModel):
    similar_cases: list[SimilarCase] = Field(default_factory=list)
    top_features: list[dict[str, float]] = Field(default_factory=list)


class MLScoredTransaction(BaseModel):
    transaction_id: str
    account_id: str
    ml_score: float = Field(ge=0.0, le=1.0)
    feature_vector: dict[str, float] = Field(default_factory=dict)
    explanation: Explanation = Field(default_factory=Explanation)
    scored_at: datetime

    def to_kafka_dict(self) -> dict[str, Any]:
        return {
            "transaction_id": self.transaction_id,
            "account_id": self.account_id,
            "ml_score": self.ml_score,
            "feature_vector": self.feature_vector,
            "explanation": self.explanation.model_dump(),
            "scored_at": self.scored_at.isoformat(),
        }
