package com.prata925.infrastructure.adapter.out.messaging;

import com.prata925.domain.model.OutboxEventRecord;
import com.prata925.domain.port.out.OutboxRepositoryPort;
import com.prata925.infrastructure.config.RabbitConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
@Profile("!test")
public class OutboxPublisher {

    private static final Logger log = LoggerFactory.getLogger(OutboxPublisher.class);

    private final OutboxRepositoryPort outboxRepository;
    private final RabbitTemplate rabbitTemplate;

    public OutboxPublisher(OutboxRepositoryPort outboxRepository, RabbitTemplate rabbitTemplate) {
        this.outboxRepository = outboxRepository;
        this.rabbitTemplate = rabbitTemplate;
    }

    @Scheduled(fixedDelayString = "5000")
    public void publishPendingEvents() {
        for (OutboxEventRecord event : outboxRepository.findUnpublished(20)) {
            try {
                rabbitTemplate.convertAndSend(RabbitConfig.EXCHANGE, "outbox", event.payload());
                outboxRepository.markPublished(event.id());
                log.debug("Published outbox event {}", event.id());
            } catch (Exception e) {
                log.warn("Failed to publish outbox event {}: {}", event.id(), e.getMessage());
            }
        }
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onOutboxEvent(OutboxEventCreated event) {
        publishPendingEvents();
    }

    public record OutboxEventCreated(java.util.UUID eventId) {}
}
