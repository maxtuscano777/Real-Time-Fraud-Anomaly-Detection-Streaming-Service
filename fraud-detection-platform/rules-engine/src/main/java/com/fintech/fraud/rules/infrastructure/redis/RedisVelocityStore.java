package com.fintech.fraud.rules.infrastructure.redis;

import com.fintech.fraud.rules.domain.port.VelocityStore;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.time.Duration;

public class RedisVelocityStore implements VelocityStore {

    private static final String KEY_PREFIX = "velocity:account:";

    private final StringRedisTemplate redis;

    public RedisVelocityStore(StringRedisTemplate redis) {
        this.redis = redis;
    }

    @Override
    public long incrementAndGet(String accountId, int windowSeconds) {
        String key = KEY_PREFIX + accountId;
        Long count = redis.opsForValue().increment(key);
        if (count != null && count == 1L) {
            redis.expire(key, Duration.ofSeconds(windowSeconds));
        }
        return count == null ? 0L : count;
    }
}
