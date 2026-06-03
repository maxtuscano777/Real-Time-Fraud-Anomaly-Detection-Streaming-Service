from datetime import datetime

from ml_scoring.domain.models import TransactionEvent
from ml_scoring.domain.ports import EntityCachePort

FEATURE_NAMES = [
    "amount",
    "hour_of_day",
    "merchant_category_code",
    "account_age_days",
    "tx_count_24h",
    "country_mismatch",
]


class FeatureBuilder:
    """Builds model feature vector from transaction + cached entity data."""

    MERCHANT_CODES = {
        "retail": 1,
        "travel": 2,
        "gambling": 3,
        "crypto": 4,
        "other": 0,
    }

    def __init__(self, entity_cache: EntityCachePort):
        self._cache = entity_cache

    def build(self, transaction: TransactionEvent) -> dict[str, float]:
        profile = self._cache.get_account_profile(transaction.account_id)
        hour = transaction.timestamp.hour
        merchant_code = self.MERCHANT_CODES.get(transaction.merchant_category.lower(), 0)
        mismatch = (
            1.0
            if transaction.issuer_country.upper() != transaction.card_country.upper()
            else 0.0
        )
        return {
            "amount": float(transaction.amount),
            "hour_of_day": float(hour),
            "merchant_category_code": float(merchant_code),
            "account_age_days": float(profile.get("account_age_days", 30)),
            "tx_count_24h": float(profile.get("tx_count_24h", 0)),
            "country_mismatch": mismatch,
        }

    def to_vector(self, features: dict[str, float]) -> list[float]:
        return [features[name] for name in FEATURE_NAMES]

    @staticmethod
    def top_features(features: dict[str, float], limit: int = 3) -> list[dict[str, float]]:
        ranked = sorted(features.items(), key=lambda kv: abs(kv[1]), reverse=True)
        return [{"name": k, "value": v} for k, v in ranked[:limit]]
