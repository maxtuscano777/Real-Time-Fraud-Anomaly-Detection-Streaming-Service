package com.fintech.fraud.rules.domain.rules;

import com.fintech.fraud.rules.domain.model.RuleHit;
import com.fintech.fraud.rules.domain.model.Severity;
import com.fintech.fraud.rules.domain.model.Transaction;
import com.fintech.fraud.rules.domain.port.FraudRule;

import java.util.Optional;

public class GeographyRule implements FraudRule {

    public static final String RULE_ID = "GEOGRAPHY";

    @Override
    public String ruleId() {
        return RULE_ID;
    }

    @Override
    public Optional<RuleHit> evaluate(Transaction transaction) {
        String issuer = transaction.issuerCountry();
        String card = transaction.cardCountry();
        if (issuer != null && card != null && !issuer.equalsIgnoreCase(card)) {
            return Optional.of(new RuleHit(
                    RULE_ID,
                    Severity.HIGH,
                    "Issuer country " + issuer + " mismatches card country " + card));
        }
        return Optional.empty();
    }
}
