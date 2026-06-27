package com.prata925.application.service;

import com.prata925.domain.model.SupplierProduct;
import com.prata925.domain.model.SyncRunRecord;
import com.prata925.domain.port.out.CatalogRepositoryPort;
import com.prata925.domain.port.out.SilverbeneCatalogPort;
import com.prata925.infrastructure.adapter.in.web.dto.SyncStatusResponse;
import com.prata925.infrastructure.adapter.out.cache.RedisCatalogCache;
import com.prata925.infrastructure.adapter.out.messaging.CatalogSyncProducer;
import io.micrometer.core.instrument.Counter;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class CatalogSyncService {

    private static final UUID SILVERBENE_SUPPLIER = UUID.fromString("b0000001-0000-4000-8000-000000000001");

    private final SilverbeneCatalogPort silverbeneCatalogPort;
    private final CatalogRepositoryPort catalogRepository;
    private final RedisCatalogCache catalogCache;
    private final CatalogSyncProducer catalogSyncProducer;
    private final Counter catalogSyncCounter;
    private final AtomicReference<SyncStatusResponse> lastStatus = new AtomicReference<>(idleStatus());

    public CatalogSyncService(
            SilverbeneCatalogPort silverbeneCatalogPort,
            CatalogRepositoryPort catalogRepository,
            RedisCatalogCache catalogCache,
            CatalogSyncProducer catalogSyncProducer,
            Counter catalogSyncCounter) {
        this.silverbeneCatalogPort = silverbeneCatalogPort;
        this.catalogRepository = catalogRepository;
        this.catalogCache = catalogCache;
        this.catalogSyncProducer = catalogSyncProducer;
        this.catalogSyncCounter = catalogSyncCounter;
    }

    public SyncStatusResponse triggerSync(String triggeredBy) {
        catalogSyncProducer.publishSyncRequested(triggeredBy);
        SyncStatusResponse status = new SyncStatusResponse();
        status.setStatus("QUEUED");
        status.setMessage("Sincronização enfileirada");
        lastStatus.set(status);
        return status;
    }

    public SyncStatusResponse getStatus() {
        return catalogRepository
                .findLatestSyncRun(SILVERBENE_SUPPLIER)
                .map(this::toStatus)
                .orElse(lastStatus.get());
    }

    @Scheduled(cron = "${app.catalog.sync-cron:0 0 */6 * * *}")
    public void scheduledSync() {
        runSync("scheduler");
    }

    public SyncStatusResponse runSync(String source) {
        SyncRunRecord run = catalogRepository.startSyncRun(SILVERBENE_SUPPLIER);
        try {
            List<SupplierProduct> products = silverbeneCatalogPort.fetchCatalog();
            int synced = 0;
            for (SupplierProduct product : products) {
                long priceCents = Math.round(product.costCents() * 3.0);
                catalogRepository.upsertSupplierProduct(SILVERBENE_SUPPLIER, product, priceCents);
                synced++;
            }
            catalogRepository.finishSyncRun(run.id(), "COMPLETED", synced, "Sync from " + source);
            catalogCache.evictAll();
            catalogSyncCounter.increment();
            SyncStatusResponse status = toStatus(catalogRepository.findLatestSyncRun(SILVERBENE_SUPPLIER).orElse(run));
            lastStatus.set(status);
            return status;
        } catch (Exception e) {
            catalogRepository.finishSyncRun(run.id(), "FAILED", 0, e.getMessage());
            SyncStatusResponse status = new SyncStatusResponse();
            status.setStatus("FAILED");
            status.setMessage(e.getMessage());
            lastStatus.set(status);
            return status;
        }
    }

    private SyncStatusResponse toStatus(SyncRunRecord run) {
        SyncStatusResponse status = new SyncStatusResponse();
        status.setStatus(run.status());
        status.setProductsSynced(run.productsSynced());
        status.setMessage(run.message());
        if (run.finishedAt() != null) {
            status.setLastSyncAt(run.finishedAt().atOffset(java.time.ZoneOffset.UTC));
        } else if (run.startedAt() != null) {
            status.setLastSyncAt(run.startedAt().atOffset(java.time.ZoneOffset.UTC));
        }
        return status;
    }

    private static SyncStatusResponse idleStatus() {
        SyncStatusResponse status = new SyncStatusResponse();
        status.setStatus("IDLE");
        status.setProductsSynced(0);
        return status;
    }
}
