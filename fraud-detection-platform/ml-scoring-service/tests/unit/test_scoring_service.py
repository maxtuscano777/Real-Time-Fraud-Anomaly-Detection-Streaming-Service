from datetime import datetime, timezone

from ml_scoring.application.feature_builder import FeatureBuilder
from ml_scoring.application.scoring_service import ScoringService
from ml_scoring.domain.models import Explanation, SimilarCase, TransactionEvent
from ml_scoring.domain.ports import EntityCachePort, ModelScoringPort, VectorSearchPort


class FakeCache(EntityCachePort):
    def get_account_profile(self, account_id: str) -> dict:
        return {"account_age_days": 10, "tx_count_24h": 15}


class FakeModel(ModelScoringPort):
    def score(self, features: list[float]) -> float:
        return 0.82


class FakeVector(VectorSearchPort):
    def explain(self, feature_vector: dict[str, float]) -> Explanation:
        return Explanation(
            similar_cases=[SimilarCase(case_id="c1", similarity=0.9, label="fraud")]
        )


def test_score_transaction():
    service = ScoringService(
        FeatureBuilder(FakeCache()),
        FakeModel(),
        FakeVector(),
    )
    tx = TransactionEvent(
        transaction_id="tx-1",
        account_id="a1",
        amount=9000.0,
        currency="USD",
        timestamp=datetime.now(timezone.utc),
        merchant_category="gambling",
        issuer_country="US",
        card_country="RU",
        ip_address="1.2.3.4",
    )
    result = service.score(tx)
    assert result.ml_score == 0.82
    assert result.explanation.similar_cases[0].label == "fraud"
