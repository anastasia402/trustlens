package com.trustlens.risk.infrastructure.adapter.out.messaging;

import com.trustlens.risk.domain.model.OutboxMessage;
import com.trustlens.risk.infrastructure.config.RabbitMqConfig;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageBuilder;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;

@Component
public class RabbitMqMessagePublisher {

    private final RabbitTemplate rabbitTemplate;

    public RabbitMqMessagePublisher(
        RabbitTemplate rabbitTemplate
    ) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publish(OutboxMessage outboxMessage)
        throws Exception {

        CorrelationData correlationData =
            new CorrelationData(
                outboxMessage.id().toString()
            );

        Message message = MessageBuilder
            .withBody(
                outboxMessage.payload()
                    .getBytes(StandardCharsets.UTF_8)
            )
            .setContentType(
                MessageProperties.CONTENT_TYPE_JSON
            )
            .setContentEncoding("UTF-8")
            .setDeliveryMode(
                MessageDeliveryMode.PERSISTENT
            )
            .setMessageId(
                outboxMessage.id().toString()
            )
            .build();

        rabbitTemplate.send(
            RabbitMqConfig.ANALYSIS_EXCHANGE,
            outboxMessage.routingKey(),
            message,
            correlationData
        );

        CorrelationData.Confirm confirm =
            correlationData.getFuture()
                .get(5, TimeUnit.SECONDS);

        if (!confirm.isAck()) {
            throw new IllegalStateException(
                "RabbitMQ rejected message: "
                    + confirm.getReason()
            );
        }

        if (correlationData.getReturned() != null) {
            throw new IllegalStateException(
                "RabbitMQ message could not be routed"
            );
        }
    }
}
