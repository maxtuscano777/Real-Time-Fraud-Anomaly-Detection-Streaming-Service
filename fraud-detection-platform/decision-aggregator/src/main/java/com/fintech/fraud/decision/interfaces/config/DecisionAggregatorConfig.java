package com.fintech.fraud.decision.interfaces.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fintech.fraud.decision.application.DecisionService;
import com.fintech.fraud.decision.domain.ScoringPolicy;
import com.fintech.fraud.decision.infrastructure.kafka.FraudAlertEvent;
import com.fintech.fraud.decision.infrastructure.kafka.JsonSerde;
import com.fintech.fraud.decision.infrastructure.kafka.MLScoredEvent;
import com.fintech.fraud.decision.infrastructure.kafka.RuleScoredEvent;
import com.fintech.fraud.decision.infrastructure.kafka.ScoredTransactionEvent;
import com.fintech.fraud.decision.infrastructure.persistence.DecisionPersistenceHandler;
import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.streams.StreamsBuilder;
import org.apache.kafka.streams.kstream.Consumed;
import org.apache.kafka.streams.kstream.Produced;
import org.apache.kafka.streams.kstream.StreamJoined;
import org.slf4j.MDC;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafkaStreams;

import java.time.Duration;
import java.util.function.Consumer;

@Configuration
@EnableConfigurationProperties(FraudDecisionProperties.class)
@EnableKafkaStreams
public class DecisionAggregatorConfig {

    @Bean
    ObjectMapper objectMapper() {
        return new ObjectMapper();
    }

    @Bean
    ScoringPolicy scoringPolicy(FraudDecisionProperties properties) {
        var d = properties.decision();
        return new ScoringPolicy(d.ruleWeight(), d.mlWeight(), d.allowThreshold(), d.blockThreshold());
    }

    @Bean
    DecisionService decisionService(ScoringPolicy scoringPolicy) {
        return new DecisionService(scoringPolicy);
    }

    @Bean
    Consumer<StreamsBuilder> decisionTopology(
            DecisionService decisionService,
            DecisionPersistenceHandler persistenceHandler,
            ObjectMapper objectMapper,
            FraudDecisionProperties properties) {
        var ruleSerde = new JsonSerde<>(RuleScoredEvent.class, objectMapper);
        var mlSerde = new JsonSerde<>(MLScoredEvent.class, objectMapper);
        var scoredSerde = new JsonSerde<>(ScoredTransactionEvent.class, objectMapper);
        var alertSerde = new JsonSerde<>(FraudAlertEvent.class, objectMapper);

        Duration grace = Duration.ofSeconds(properties.kafka().joinGraceSeconds());

        return builder -> {
            var ruleStream = builder.stream(
                    properties.kafka().ruleScoredTopic(),
                    Consumed.with(Serdes.String(), ruleSerde));
            var mlStream = builder.stream(
                    properties.kafka().mlScoredTopic(),
                    Consumed.with(Serdes.String(), mlSerde));

            var scoredStream = ruleStream.join(
                    mlStream,
                    decisionService::aggregate,
                    StreamJoined.with(Serdes.String(), ruleSerde, mlSerde).withGracePeriod(grace));

            scoredStream
                    .peek((key, scored) -> {
                        MDC.put("trace_id", scored.transactionId());
                        persistenceHandler.persist(scored);
                        MDC.remove("trace_id");
                    })
                    .to(properties.kafka().scoredTopic(), Produced.with(Serdes.String(), scoredSerde));

            scoredStream
                    .filter((key, scored) -> decisionService.shouldAlert(scored))
                    .mapValues(FraudAlertEvent::from)
                    .to(properties.kafka().alertsTopic(), Produced.with(Serdes.String(), alertSerde));
        };
    }
}
