package com.prata925.infrastructure.adapter.in.web;

import com.prata925.application.service.CatalogSyncService;
import com.prata925.application.service.OpsOverviewService;
import com.prata925.application.service.OrderService;
import com.prata925.application.service.PaymentWebhookService;
import com.prata925.infrastructure.adapter.in.web.api.AdminApi;
import com.prata925.infrastructure.adapter.in.web.dto.OpsOverview;
import com.prata925.infrastructure.adapter.in.web.dto.OrderSummary;
import com.prata925.infrastructure.adapter.in.web.dto.SyncStatusResponse;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AdminController implements AdminApi {

    private final CatalogSyncService catalogSyncService;
    private final OpsOverviewService opsOverviewService;
    private final OrderService orderService;
    private final PaymentWebhookService paymentWebhookService;

    public AdminController(
            CatalogSyncService catalogSyncService,
            OpsOverviewService opsOverviewService,
            OrderService orderService,
            PaymentWebhookService paymentWebhookService) {
        this.catalogSyncService = catalogSyncService;
        this.opsOverviewService = opsOverviewService;
        this.orderService = orderService;
        this.paymentWebhookService = paymentWebhookService;
    }

    @Override
    public ResponseEntity<SyncStatusResponse> triggerCatalogSync() {
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(catalogSyncService.triggerSync("admin"));
    }

    @Override
    public ResponseEntity<SyncStatusResponse> getCatalogSyncStatus() {
        return ResponseEntity.ok(catalogSyncService.getStatus());
    }

    @Override
    public ResponseEntity<OpsOverview> getOpsOverview() {
        return ResponseEntity.ok(opsOverviewService.getOverview());
    }

    @Override
    public ResponseEntity<List<OrderSummary>> listAdminOrders(String status) {
        return ResponseEntity.ok(orderService.listAdminOrders(status));
    }

    @Override
    public ResponseEntity<Void> reprocessOrderWebhook(UUID orderId) {
        paymentWebhookService.reprocessOrderWebhook(orderId);
        return ResponseEntity.status(HttpStatus.ACCEPTED).build();
    }
}
