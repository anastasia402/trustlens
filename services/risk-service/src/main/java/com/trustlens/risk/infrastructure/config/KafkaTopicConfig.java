package com.trustlens.risk.infrastructure.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {

    @Bean
    public NewTopic analysisResultsTopic() {
        return createTopic("analysis.results");
    }

    @Bean
    public NewTopic riskEventsTopic() {
        return createTopic("risk.events");
    }

    @Bean
    public NewTopic listingDeadLetterTopic() {
        return createTopic("marketplace.listings.DLT");
    }

    @Bean
    public NewTopic reviewDeadLetterTopic() {
        return createTopic("marketplace.reviews.DLT");
    }

    @Bean
    public NewTopic analysisResultsDeadLetterTopic() {
        return createTopic("analysis.results.DLT");
    }

    private NewTopic createTopic(String name) {
        return TopicBuilder.name(name)
            .partitions(3)
            .replicas(1)
            .build();
    }
}
