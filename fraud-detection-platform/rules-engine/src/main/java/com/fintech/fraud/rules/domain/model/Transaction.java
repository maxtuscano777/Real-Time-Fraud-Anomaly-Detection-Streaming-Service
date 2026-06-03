package com.fintech.fraud.rules.domain.model;

import java.time.Instant;

public record Transaction(
        String transactionId,
        String accountId,
        double amount,
        String currency,
        Instant timestamp,
        String merchantCategory,
        String issuerCountry,
        String cardCountry,
        String ipAddress) {}
