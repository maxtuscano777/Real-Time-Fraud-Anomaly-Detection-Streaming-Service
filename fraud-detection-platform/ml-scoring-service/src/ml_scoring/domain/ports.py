from abc import ABC, abstractmethod
from typing import Any

from ml_scoring.domain.models import Explanation, TransactionEvent


class EntityCachePort(ABC):
    @abstractmethod
    def get_account_profile(self, account_id: str) -> dict[str, Any]:
        pass


class ModelScoringPort(ABC):
    @abstractmethod
    def score(self, features: list[float]) -> float:
        pass


class VectorSearchPort(ABC):
    @abstractmethod
    def explain(self, feature_vector: dict[str, float]) -> Explanation:
        pass
