package com.fintech.fraud.rules.interfaces.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fintech.fraud.rules.application.FraudDetectionTopology;
import com.fintech.fraud.rules.application.RuleEvaluationService;
import com.fintech.fraud.rules.domain.port.FraudRule;
import com.fintech.fraud.rules.domain.rules.BlocklistRule;
import com.fintech.fraud.rules.domain.rules.GeographyRule;
import com.fintech.fraud.rules.domain.rules.ThresholdRule;
import com.fintech.fraud.rules.domain.rules.VelocityRule;
import com.fintech.fraud.rules.infrastructure.kafka.RuleScoredEvent;
import com.fintech.fraud.rules.infrastructure.kafka.TransactionEvent;
import com.fintech.fraud.rules.infrastructure.kafka.JsonSerde;
import com.fintech.fraud.rules.infrastructure.kafka.TransactionMapper;
import com.fintech.fraud.rules.infrastructure.redis.RedisBlocklistStore;
import com.fintech.fraud.rules.infrastructure.redis.RedisVelocityStore;
import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.streams.StreamsBuilder;
import org.apache.kafka.streams.kstream.Consumed;
import org.apache.kafka.streams.kstream.Produced;
import org.apache.kafka.streams.kstream.KStream;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.kafka.annotation.EnableKafkaStreams;
import org.springframework.kafka.config.KafkaStreamsInfrastructureCustomizer;

import java.util.List;
import java.util.function.Consumer;

@Configuration
@EnableConfigurationProperties(FraudRulesProperties.class)
@EnableKafkaStreams
public class RulesEngineConfig {

    @Bean
    ObjectMapper objectMapper() {
        return new ObjectMapper().registerModule(new JavaTimeModule());
    }

    @Bean
    RedisBlocklistStore blocklistStore(StringRedisTemplate redis) {
        return new RedisBlocklistStore(redis);
    }

    @Bean
    RedisVelocityStore velocityStore(StringRedisTemplate redis) {
        return new RedisVelocityStore(redis);
    }

    @Bean
    RuleEvaluationService ruleEvaluationService(
            RedisBlocklistStore blocklistStore,
            RedisVelocityStore velocityStore,
            FraudRulesProperties properties) {
        List<FraudRule> rules = List.of(
                new VelocityRule(
                        velocityStore,
                        properties.rules().velocity().windowSeconds(),
                        properties.rules().velocity().maxTransactions()),
                new BlocklistRule(blocklistStore),
                new ThresholdRule(properties.rules().threshold().amount()),
                new GeographyRule());
        return new RuleEvaluationService(rules);
    }

    @Bean
    Consumer<StreamsBuilder> fraudDetectionTopology(
            RuleEvaluationService ruleEvaluationService,
            ObjectMapper objectMapper,
            FraudRulesProperties properties) {
        var inputSerde = new JsonSerde<>(TransactionEvent.class, objectMapper);
        var outputSerde = new JsonSerde<>(RuleScoredEvent.class, objectMapper);

        return builder -> {
            KStream<String, TransactionEvent> stream = builder.stream(
                    properties.kafka().inputTopic(),
                    Consumed.with(Serdes.String(), inputSerde));

            stream.mapValues(TransactionMapper::fromEvent)
                    .mapValues(ruleEvaluationService::evaluate)
                    .mapValues(RuleScoredEvent::from)
                    .to(properties.kafka().outputTopic(), Produced.with(Serdes.String(), outputSerde));
        };
    }
}
