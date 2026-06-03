package com.fintech.fraud.rules.domain.port;

public interface BlocklistStore {
    boolean isAccountBlocked(String accountId);

    boolean isIpBlocked(String ipAddress);
}
