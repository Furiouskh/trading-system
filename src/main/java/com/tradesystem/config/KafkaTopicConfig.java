package com.tradesystem.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {

    @Bean
    NewTopic marketDataTopic(AppProperties properties) {
        return TopicBuilder.name(properties.getTopics().getMarketData()).partitions(3).replicas(1).build();
    }

    @Bean
    NewTopic tradingSignalsTopic(AppProperties properties) {
        return TopicBuilder.name(properties.getTopics().getTradingSignals()).partitions(3).replicas(1).build();
    }

    @Bean
    NewTopic riskChecksTopic(AppProperties properties) {
        return TopicBuilder.name(properties.getTopics().getRiskChecks()).partitions(3).replicas(1).build();
    }

    @Bean
    NewTopic brokerOrdersTopic(AppProperties properties) {
        return TopicBuilder.name(properties.getTopics().getBrokerOrders()).partitions(3).replicas(1).build();
    }

    @Bean
    NewTopic positionUpdatesTopic(AppProperties properties) {
        return TopicBuilder.name(properties.getTopics().getPositionUpdates()).partitions(3).replicas(1).build();
    }

    @Bean
    NewTopic liveUpdatesTopic(AppProperties properties) {
        return TopicBuilder.name(properties.getTopics().getLiveUpdates()).partitions(3).replicas(1).build();
    }
}

