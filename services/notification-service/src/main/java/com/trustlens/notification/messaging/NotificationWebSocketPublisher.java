package com.trustlens.notification.messaging;

import com.trustlens.notification.dto.NotificationResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class NotificationWebSocketPublisher {

    private static final Logger log =
        LoggerFactory.getLogger(
            NotificationWebSocketPublisher.class
        );

    private final SimpMessagingTemplate messagingTemplate;

    public NotificationWebSocketPublisher(
        SimpMessagingTemplate messagingTemplate
    ) {
        this.messagingTemplate = messagingTemplate;
    }

    @TransactionalEventListener(
        phase = TransactionPhase.AFTER_COMMIT
    )
    public void publish(NotificationResponse notification) {

        try {
            messagingTemplate.convertAndSend(
                "/topic/notifications",
                notification
            );

            log.info(
                "Broadcast notification: {}",
                notification.id()
            );

        } catch (RuntimeException exception) {

            log.warn(
                "WebSocket delivery failed for notification {}",
                notification.id(),
                exception
            );
        }
    }
}
