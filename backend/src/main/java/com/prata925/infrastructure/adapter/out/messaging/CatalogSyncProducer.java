package com.prata925.infrastructure.adapter.out.messaging;

import com.prata925.infrastructure.config.RabbitConfig;
import java.util.Map;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("!test")
public class CatalogSyncProducer {

    private final RabbitTemplate rabbitTemplate;

    public CatalogSyncProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publishSyncRequested(String triggeredBy) {
        rabbitTemplate.convertAndSend(
                RabbitConfig.EXCHANGE, "catalog.sync", Map.of("triggeredBy", triggeredBy, "timestamp", java.time.Instant.now().toString()));
    }
}
