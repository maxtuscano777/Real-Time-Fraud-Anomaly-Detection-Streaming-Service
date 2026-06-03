package com.fintech.fraud.rules.infrastructure.redis;

import com.fintech.fraud.rules.domain.port.BlocklistStore;
import org.springframework.data.redis.core.StringRedisTemplate;

public class RedisBlocklistStore implements BlocklistStore {

    private static final String ACCOUNT_KEY = "blocklist:accounts";
    private static final String IP_KEY = "blocklist:ips";

    private final StringRedisTemplate redis;

    public RedisBlocklistStore(StringRedisTemplate redis) {
        this.redis = redis;
    }

    @Override
    public boolean isAccountBlocked(String accountId) {
        Boolean member = redis.opsForSet().isMember(ACCOUNT_KEY, accountId);
        return Boolean.TRUE.equals(member);
    }

    @Override
    public boolean isIpBlocked(String ipAddress) {
        Boolean member = redis.opsForSet().isMember(IP_KEY, ipAddress);
        return Boolean.TRUE.equals(member);
    }
}
