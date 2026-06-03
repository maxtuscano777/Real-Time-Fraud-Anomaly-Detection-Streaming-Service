package com.fintech.fraud.rules.infrastructure.kafka;

import com.fintech.fraud.rules.domain.model.Transaction;

import java.time.Instant;

public final class TransactionMapper {

    private TransactionMapper() {}

    public static Transaction fromEvent(TransactionEvent event) {
        return new Transaction(
                event.transactionId(),
                event.accountId(),
                event.amount(),
                event.currency(),
                Instant.parse(event.timestamp()),
                event.merchantCategory(),
                event.issuerCountry(),
                event.cardCountry(),
                event.ipAddress());
    }
}
