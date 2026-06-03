package com.fintech.fraud.rules.domain.port;

public interface VelocityStore {
    long incrementAndGet(String accountId, int windowSeconds);
}
