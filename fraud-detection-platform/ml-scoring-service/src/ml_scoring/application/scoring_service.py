from datetime import datetime, timezone

from ml_scoring.application.feature_builder import FeatureBuilder
from ml_scoring.application.score_merger import ScoreMerger
from ml_scoring.domain.models import MLScoredTransaction, TransactionEvent
from ml_scoring.domain.ports import ModelScoringPort, VectorSearchPort


class ScoringService:
    def __init__(
        self,
        feature_builder: FeatureBuilder,
        model: ModelScoringPort,
        vector_search: VectorSearchPort,
        score_merger: ScoreMerger | None = None,
    ):
        self._features = feature_builder
        self._model = model
        self._vector = vector_search
        self._merger = score_merger or ScoreMerger()

    def score(self, transaction: TransactionEvent) -> MLScoredTransaction:
        feature_map = self._features.build(transaction)
        vector = self._features.to_vector(feature_map)
        raw_score = self._model.score(vector)
        ml_score = self._merger.merge([raw_score])
        explanation = self._vector.explain(feature_map)
        explanation.top_features = FeatureBuilder.top_features(feature_map)
        return MLScoredTransaction(
            transaction_id=transaction.transaction_id,
            account_id=transaction.account_id,
            ml_score=ml_score,
            feature_vector=feature_map,
            explanation=explanation,
            scored_at=datetime.now(timezone.utc),
        )
