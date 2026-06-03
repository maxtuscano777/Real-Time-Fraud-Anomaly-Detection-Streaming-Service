package com.fintech.fraud.rules.domain.model;

public record RuleHit(String ruleId, Severity severity, String message) {}
