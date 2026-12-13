package com.trustlens.risk.infrastructure.adapter.out.messaging;

import com.trustlens.risk.application.port.out.OutboxMessageRepository;
import com.trustlens.risk.domain.model.OutboxMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class OutboxRelay {

    private static final Logger log =
        LoggerFactory.getLogger(OutboxRelay.class);

    private final OutboxMessageRepository repository;
    private final RabbitMqMessagePublisher rabbitPublisher;
    private final KafkaMessagePublisher kafkaPublisher;

    public OutboxRelay(
        OutboxMessageRepository repository,
        RabbitMqMessagePublisher rabbitPublisher,
        KafkaMessagePublisher kafkaPublisher
    ) {
        this.repository = repository;
        this.rabbitPublisher = rabbitPublisher;
        this.kafkaPublisher = kafkaPublisher;
    }

    @Scheduled(
        fixedDelayString =
            "${trustlens.outbox.poll-interval-ms:2000}"
    )
    public void publishPendingMessages() {

        for (OutboxMessage message : repository.findPending(20)) {

            try {

                switch (message.destination()) {

                    case "RABBITMQ" ->
                        rabbitPublisher.publish(message);

                    case "KAFKA" ->
                        kafkaPublisher.publish(message);

                    default ->
                        throw new IllegalArgumentException(
                            "Unsupported destination: "
                                + message.destination()
                        );
                }

                repository.markPublished(message.id());

                log.info(
                    "Outbox message published: id={}, destination={}",
                    message.id(),
                    message.destination()
                );

            } catch (InterruptedException exception) {

                Thread.currentThread().interrupt();

                repository.markFailed(
                    message.id(),
                    "InterruptedException"
                );

                break;

            } catch (Exception exception) {

                repository.markFailed(
                    message.id(),
                    exception.getClass().getSimpleName()
                );

                log.warn(
                    "Outbox publishing failed: id={}, destination={}",
                    message.id(),
                    message.destination(),
                    exception
                );
            }
        }
    }
}
