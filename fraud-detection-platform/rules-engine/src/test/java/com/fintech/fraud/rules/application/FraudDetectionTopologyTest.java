package com.fintech.fraud.rules.application;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fintech.fraud.rules.domain.model.Severity;
import com.fintech.fraud.rules.domain.model.Transaction;
import com.fintech.fraud.rules.domain.port.BlocklistStore;
import com.fintech.fraud.rules.domain.port.VelocityStore;
import com.fintech.fraud.rules.domain.rules.BlocklistRule;
import com.fintech.fraud.rules.domain.rules.GeographyRule;
import com.fintech.fraud.rules.domain.rules.ThresholdRule;
import com.fintech.fraud.rules.domain.rules.VelocityRule;
import com.fintech.fraud.rules.infrastructure.kafka.JsonSerde;
import com.fintech.fraud.rules.infrastructure.kafka.RuleScoredEvent;
import com.fintech.fraud.rules.infrastructure.kafka.TransactionEvent;
import com.fintech.fraud.rules.infrastructure.kafka.TransactionMapper;
import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.streams.StreamsBuilder;
import org.apache.kafka.streams.TestInputTopic;
import org.apache.kafka.streams.TestOutputTopic;
import org.apache.kafka.streams.TopologyTestDriver;
import org.apache.kafka.streams.kstream.Consumed;
import org.apache.kafka.streams.kstream.Produced;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class FraudDetectionTopologyTest {

    @Test
    void topologyProducesRuleScoredEvent() {
        ObjectMapper mapper = new ObjectMapper();
        var velocity = new VelocityStore() {
            @Override
            public long incrementAndGet(String accountId, int windowSeconds) {
                return 1L;
            }
        };
        var blocklist = new BlocklistStore() {
            @Override
            public boolean isAccountBlocked(String accountId) {
                return false;
            }

            @Override
            public boolean isIpBlocked(String ipAddress) {
                return false;
            }
        };
        var service = new RuleEvaluationService(List.of(
                new VelocityRule(velocity, 300, 10),
                new BlocklistRule(blocklist),
                new ThresholdRule(10_000),
                new GeographyRule()));

        var inputSerde = new JsonSerde<>(TransactionEvent.class, mapper);
        var outputSerde = new JsonSerde<>(RuleScoredEvent.class, mapper);

        StreamsBuilder builder = new StreamsBuilder();
        builder.stream("transactions.raw", Consumed.with(Serdes.String(), inputSerde))
                .mapValues(TransactionMapper::fromEvent)
                .mapValues(service::evaluate)
                .mapValues(RuleScoredEvent::from)
                .to("transactions.rule_scored", Produced.with(Serdes.String(), outputSerde));

        try (TopologyTestDriver driver = new TopologyTestDriver(builder.build())) {
            TestInputTopic<String, TransactionEvent> input =
                    driver.createInputTopic("transactions.raw", Serdes.String().serializer(), inputSerde.serializer());
            TestOutputTopic<String, RuleScoredEvent> output =
                    driver.createOutputTopic("transactions.rule_scored", Serdes.String().deserializer(), outputSerde.deserializer());

            input.pipeInput("tx-1", new TransactionEvent(
                    "tx-1", "acc-1", 50.0, "USD", Instant.now().toString(),
                    "retail", "US", "GB", "10.0.0.1"));

            RuleScoredEvent scored = output.readValue();
            assertThat(scored.transactionId()).isEqualTo("tx-1");
            assertThat(scored.ruleHits()).isNotEmpty();
            assertThat(scored.ruleHits().getFirst().ruleId()).isEqualTo("GEOGRAPHY");
            assertThat(scored.ruleHits().getFirst().severity()).isEqualTo(Severity.HIGH.name());
        }
    }
}
