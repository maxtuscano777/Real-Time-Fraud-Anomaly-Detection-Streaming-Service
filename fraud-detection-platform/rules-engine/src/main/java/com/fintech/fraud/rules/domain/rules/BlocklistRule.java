package com.fintech.fraud.rules.domain.rules;

import com.fintech.fraud.rules.domain.model.RuleHit;
import com.fintech.fraud.rules.domain.model.Severity;
import com.fintech.fraud.rules.domain.model.Transaction;
import com.fintech.fraud.rules.domain.port.BlocklistStore;
import com.fintech.fraud.rules.domain.port.FraudRule;

import java.util.Optional;

public class BlocklistRule implements FraudRule {

    public static final String RULE_ID = "BLOCKLIST";

    private final BlocklistStore blocklistStore;

    public BlocklistRule(BlocklistStore blocklistStore) {
        this.blocklistStore = blocklistStore;
    }

    @Override
    public String ruleId() {
        return RULE_ID;
    }

    @Override
    public Optional<RuleHit> evaluate(Transaction transaction) {
        if (blocklistStore.isAccountBlocked(transaction.accountId())) {
            return Optional.of(new RuleHit(RULE_ID, Severity.CRITICAL, "Account is blocklisted"));
        }
        if (blocklistStore.isIpBlocked(transaction.ipAddress())) {
            return Optional.of(new RuleHit(RULE_ID, Severity.CRITICAL, "IP address is blocklisted"));
        }
        return Optional.empty();
    }
}
