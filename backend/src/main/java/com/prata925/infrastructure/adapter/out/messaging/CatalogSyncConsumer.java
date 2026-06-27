package com.prata925.infrastructure.adapter.out.messaging;

import com.prata925.application.service.CatalogSyncService;
import com.prata925.infrastructure.config.RabbitConfig;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("!test")
public class CatalogSyncConsumer {

    private static final Logger log = LoggerFactory.getLogger(CatalogSyncConsumer.class);

    private final CatalogSyncService catalogSyncService;

    public CatalogSyncConsumer(CatalogSyncService catalogSyncService) {
        this.catalogSyncService = catalogSyncService;
    }

    @RabbitListener(queues = RabbitConfig.CATALOG_SYNC_QUEUE)
    public void onCatalogSync(Map<String, Object> message) {
        log.info("Catalog sync message received: {}", message);
        catalogSyncService.runSync("queue");
    }
}
