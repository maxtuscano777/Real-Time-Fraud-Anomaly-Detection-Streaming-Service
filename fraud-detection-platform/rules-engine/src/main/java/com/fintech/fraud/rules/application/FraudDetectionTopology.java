package com.fintech.fraud.rules.application;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fintech.fraud.rules.domain.model.RuleScoredTransaction;
import com.fintech.fraud.rules.domain.model.Transaction;
import com.fintech.fraud.rules.infrastructure.kafka.JsonSerde;
import com.fintech.fraud.rules.infrastructure.kafka.TransactionMapper;
import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.streams.StreamsBuilder;
import org.apache.kafka.streams.kstream.Consumed;
import org.apache.kafka.streams.kstream.Produced;
import org.slf4j.MDC;

import java.util.Map;
import java.util.function.Consumer;

public class FraudDetectionTopology {

    private final RuleEvaluationService ruleEvaluationService;
    private final ObjectMapper objectMapper;
    private final String inputTopic;
    private final String outputTopic;

    public FraudDetectionTopology(
            RuleEvaluationService ruleEvaluationService,
            ObjectMapper objectMapper,
            String inputTopic,
            String outputTopic) {
        this.ruleEvaluationService = ruleEvaluationService;
        this.objectMapper = objectMapper;
        this.inputTopic = inputTopic;
        this.outputTopic = outputTopic;
    }

    public Consumer<StreamsBuilder> build() {
        var transactionSerde = new JsonSerde<>(Transaction.class, objectMapper);
        var scoredSerde = new JsonSerde<>(RuleScoredTransaction.class, objectMapper);

        return builder -> builder
                .stream(inputTopic, Consumed.with(Serdes.String(), transactionSerde))
                .mapValues(TransactionMapper::fromEvent)
                .mapValues(this::evaluateWithMdc)
                .to(outputTopic, Produced.with(Serdes.String(), scoredSerde));
    }

    private RuleScoredTransaction evaluateWithMdc(Transaction transaction) {
        MDC.put("trace_id", transaction.transactionId());
        try {
            return ruleEvaluationService.evaluate(transaction);
        } finally {
            MDC.remove("trace_id");
        }
    }
}
