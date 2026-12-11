package com.trustlens.marketplace.infrastructure.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {

    @Bean
    public NewTopic sellersTopic() {
        return TopicBuilder.name("marketplace.sellers")
            .partitions(3)
            .replicas(1)
            .build();
    }

    @Bean
    public NewTopic listingsTopic() {
        return TopicBuilder.name("marketplace.listings")
            .partitions(3)
            .replicas(1)
            .build();
    }

    @Bean
    public NewTopic reviewsTopic() {
        return TopicBuilder.name("marketplace.reviews")
            .partitions(3)
            .replicas(1)
            .build();
    }
}
