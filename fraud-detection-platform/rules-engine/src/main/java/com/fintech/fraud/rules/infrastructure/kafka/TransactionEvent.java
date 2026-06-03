package com.fintech.fraud.rules.infrastructure.kafka;

import com.fasterxml.jackson.annotation.JsonProperty;

public record TransactionEvent(
        @JsonProperty("transaction_id") String transactionId,
        @JsonProperty("account_id") String accountId,
        double amount,
        String currency,
        String timestamp,
        @JsonProperty("merchant_category") String merchantCategory,
        @JsonProperty("issuer_country") String issuerCountry,
        @JsonProperty("card_country") String cardCountry,
        @JsonProperty("ip_address") String ipAddress) {}
