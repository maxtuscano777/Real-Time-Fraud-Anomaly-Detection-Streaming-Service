from datetime import datetime, timezone

from ml_scoring.application.feature_builder import FeatureBuilder
from ml_scoring.domain.models import TransactionEvent
from ml_scoring.domain.ports import EntityCachePort


class FakeCache(EntityCachePort):
    def get_account_profile(self, account_id: str) -> dict:
        return {"account_age_days": 100, "tx_count_24h": 5}


def test_build_features():
    builder = FeatureBuilder(FakeCache())
    tx = TransactionEvent(
        transaction_id="t1",
        account_id="a1",
        amount=500.0,
        currency="USD",
        timestamp=datetime(2025, 1, 1, 14, 0, tzinfo=timezone.utc),
        merchant_category="retail",
        issuer_country="US",
        card_country="GB",
        ip_address="1.2.3.4",
    )
    features = builder.build(tx)
    assert features["amount"] == 500.0
    assert features["hour_of_day"] == 14.0
    assert features["country_mismatch"] == 1.0
    assert len(builder.to_vector(features)) == 6
