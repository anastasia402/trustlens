package com.trustlens.risk.infrastructure.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.boot.ApplicationRunner;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;

@Configuration
public class RabbitMqConfig {

    @Bean
    public ApplicationRunner initializeRabbitMq(
        RabbitAdmin rabbitAdmin
    ) {
        return args -> rabbitAdmin.initialize();
    }

    @Bean
    public RabbitAdmin rabbitAdmin(
        ConnectionFactory connectionFactory
    ) {
        RabbitAdmin rabbitAdmin = new RabbitAdmin(connectionFactory);
        rabbitAdmin.setAutoStartup(true);
        return rabbitAdmin;
    }

    public static final String ANALYSIS_EXCHANGE =
        "analysis.exchange";

    public static final String DEAD_LETTER_EXCHANGE =
        "analysis.dead-letter.exchange";

    public static final String LISTING_QUEUE =
        "listing.analysis.queue";

    public static final String REVIEW_QUEUE =
        "review.analysis.queue";

    public static final String DEAD_LETTER_QUEUE =
        "analysis.dead-letter.queue";

    @Bean
    public Declarables analysisTopology() {

        DirectExchange analysisExchange =
            new DirectExchange(
                ANALYSIS_EXCHANGE,
                true,
                false
            );

        DirectExchange deadLetterExchange =
            new DirectExchange(
                DEAD_LETTER_EXCHANGE,
                true,
                false
            );

        Queue listingQueue = QueueBuilder
            .durable(LISTING_QUEUE)
            .deadLetterExchange(DEAD_LETTER_EXCHANGE)
            .deadLetterRoutingKey("analysis.failed")
            .build();

        Queue reviewQueue = QueueBuilder
            .durable(REVIEW_QUEUE)
            .deadLetterExchange(DEAD_LETTER_EXCHANGE)
            .deadLetterRoutingKey("analysis.failed")
            .build();

        Queue deadLetterQueue = QueueBuilder
            .durable(DEAD_LETTER_QUEUE)
            .build();

        return new Declarables(
            analysisExchange,
            deadLetterExchange,
            listingQueue,
            reviewQueue,
            deadLetterQueue,

            BindingBuilder.bind(listingQueue)
                .to(analysisExchange)
                .with("analysis.listing"),

            BindingBuilder.bind(reviewQueue)
                .to(analysisExchange)
                .with("analysis.review"),

            BindingBuilder.bind(deadLetterQueue)
                .to(deadLetterExchange)
                .with("analysis.failed")
        );
    }
}
