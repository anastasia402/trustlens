package com.trustlens.marketplace.infrastructure.adapter.out.messaging;

import com.trustlens.marketplace.infrastructure.adapter.out.persistence.JpaOutboxEventRepository;
import com.trustlens.marketplace.infrastructure.adapter.out.persistence.OutboxEventEntity;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.TimeUnit;

@Component
public class KafkaOutboxRelay {

    private static final Logger log =
        LoggerFactory.getLogger(KafkaOutboxRelay.class);

    private final JpaOutboxEventRepository repository;
    private final KafkaTemplate<String, String> kafkaTemplate;

    public KafkaOutboxRelay(
        JpaOutboxEventRepository repository,
        KafkaTemplate<String, String> kafkaTemplate
    ) {
        this.repository = repository;
        this.kafkaTemplate = kafkaTemplate;
    }

    @Scheduled(
        fixedDelayString = "${trustlens.outbox.poll-interval-ms:2000}"
    )
    @Transactional
    public void publishPendingEvents() {

        var events = repository
            .findTop50ByPublishedAtIsNullOrderByCreatedAtAscIdAsc();

        for (OutboxEventEntity event : events) {
            try {
                kafkaTemplate.send(
                    event.getTopic(),
                    event.getAggregateId().toString(),
                    event.getPayload()
                ).get(10, TimeUnit.SECONDS);

                event.markPublished();

                log.info(
                    "Published event {} to topic {}",
                    event.getId(),
                    event.getTopic()
                );

            } catch (InterruptedException exception) {

                Thread.currentThread().interrupt();

                event.markFailed("Publishing interrupted");
                break;

            } catch (Exception exception) {

                event.markFailed(
                    exception.getClass().getSimpleName()
                );

                log.warn(
                    "Failed to publish event {} to topic {}",
                    event.getId(),
                    event.getTopic(),
                    exception
                );

                break;
            }
        }
    }
}
