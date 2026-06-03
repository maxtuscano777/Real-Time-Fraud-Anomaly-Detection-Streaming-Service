package com.fintech.fraud.rules.domain.rules;

import com.fintech.fraud.rules.domain.model.Transaction;
import com.fintech.fraud.rules.domain.port.BlocklistStore;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class BlocklistRuleTest {

    @Test
    void triggersOnBlockedAccount() {
        BlocklistStore store = new BlocklistStore() {
            @Override
            public boolean isAccountBlocked(String accountId) {
                return "bad".equals(accountId);
            }

            @Override
            public boolean isIpBlocked(String ipAddress) {
                return false;
            }
        };
        var rule = new BlocklistRule(store);
        var hit = rule.evaluate(tx("bad", "1.1.1.1"));
        assertThat(hit).isPresent();
    }

    @Test
    void triggersOnBlockedIp() {
        BlocklistStore store = new BlocklistStore() {
            @Override
            public boolean isAccountBlocked(String accountId) {
                return false;
            }

            @Override
            public boolean isIpBlocked(String ipAddress) {
                return "9.9.9.9".equals(ipAddress);
            }
        };
        var rule = new BlocklistRule(store);
        assertThat(rule.evaluate(tx("ok", "9.9.9.9"))).isPresent();
    }

    private static Transaction tx(String accountId, String ip) {
        return new Transaction(
                "t1", accountId, 10.0, "USD", Instant.now(), "retail", "US", "US", ip);
    }
}
