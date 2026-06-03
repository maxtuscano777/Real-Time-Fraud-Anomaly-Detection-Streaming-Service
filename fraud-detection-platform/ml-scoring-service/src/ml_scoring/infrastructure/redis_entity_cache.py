import json
from typing import Any

import redis

from ml_scoring.domain.ports import EntityCachePort


class RedisEntityCache(EntityCachePort):
    KEY_PREFIX = "entity:account:"

    def __init__(self, client: redis.Redis):
        self._client = client

    def get_account_profile(self, account_id: str) -> dict[str, Any]:
        raw = self._client.get(f"{self.KEY_PREFIX}{account_id}")
        if raw:
            return json.loads(raw)
        return {"account_age_days": 30, "tx_count_24h": 0}

    def increment_tx_count(self, account_id: str, ttl_seconds: int = 86400) -> None:
        key = f"{self.KEY_PREFIX}{account_id}:tx24h"
        count = self._client.incr(key)
        if count == 1:
            self._client.expire(key, ttl_seconds)
        profile_key = f"{self.KEY_PREFIX}{account_id}"
        profile = self.get_account_profile(account_id)
        profile["tx_count_24h"] = int(count)
        self._client.set(profile_key, json.dumps(profile))
