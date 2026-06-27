package com.prata925.application.service;

import com.prata925.domain.port.out.CatalogRepositoryPort;
import com.prata925.domain.port.out.OpsRepositoryPort;
import com.prata925.infrastructure.adapter.in.web.dto.OpsOverview;
import com.prata925.infrastructure.config.AppProperties;
import com.prata925.infrastructure.config.RabbitConfig;
import io.micrometer.core.instrument.Counter;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.UUID;
import org.springframework.amqp.core.QueueInformation;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.stereotype.Service;

@Service
public class OpsOverviewService {

    private static final UUID SILVERBENE_SUPPLIER = UUID.fromString("b0000001-0000-4000-8000-000000000001");

    private final OpsRepositoryPort opsRepository;
    private final CatalogRepositoryPort catalogRepository;
    private final CatalogSyncService catalogSyncService;
    private final AppProperties appProperties;
    private final RabbitAdmin rabbitAdmin;
    private final Counter http5xxCounter;
    private final Counter httpTotalCounter;

    public OpsOverviewService(
            OpsRepositoryPort opsRepository,
            CatalogRepositoryPort catalogRepository,
            CatalogSyncService catalogSyncService,
            AppProperties appProperties,
            RabbitAdmin rabbitAdmin,
            Counter http5xxCounter,
            Counter httpTotalCounter) {
        this.opsRepository = opsRepository;
        this.catalogRepository = catalogRepository;
        this.catalogSyncService = catalogSyncService;
        this.appProperties = appProperties;
        this.rabbitAdmin = rabbitAdmin;
        this.http5xxCounter = http5xxCounter;
        this.httpTotalCounter = httpTotalCounter;
    }

    public OpsOverview getOverview() {
        LocalDate today = LocalDate.now();
        int ordersToday = opsRepository.countOrdersOn(today);
        int ordersThisMonth = opsRepository.countOrdersInMonth(today.getYear(), today.getMonthValue());
        long gmv = opsRepository.sumGmvInMonth(today.getYear(), today.getMonthValue());
        long avgTicket = opsRepository.averageTicketInMonth(today.getYear(), today.getMonthValue());
        int breakEven = appProperties.ops() != null ? appProperties.ops().breakEvenOrders() : 29;
        int ordersToBreakEven = Math.max(0, breakEven - ordersThisMonth);
        double totalRequests = httpTotalCounter.count();
        double errors5xx = http5xxCounter.count();
        BigDecimal errorRate = totalRequests > 0
                ? BigDecimal.valueOf(errors5xx / totalRequests * 100).setScale(2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;
        String syncStatus = catalogSyncService.getStatus().getStatus();
        Integer queueDepth = queueDepth();
        int lowStock = catalogRepository.countLowStockProducts(5);
        OpsOverview overview = new OpsOverview();
        overview.setOrdersToday(ordersToday);
        overview.setOrdersThisMonth(ordersThisMonth);
        overview.setGmvThisMonthCents(gmv);
        overview.setAverageTicketCents(avgTicket);
        overview.setBreakEvenOrders(breakEven);
        overview.setOrdersToBreakEven(ordersToBreakEven);
        overview.setConversionRatePercent(BigDecimal.valueOf(2.5));
        overview.setHttp5xxRate(errorRate);
        overview.setCatalogSyncStatus(syncStatus);
        overview.setRabbitQueueDepth(queueDepth);
        overview.setLowStockProducts(lowStock);
        overview.setSystemStatus(resolveSystemStatus(errorRate, syncStatus, lowStock));
        return overview;
    }

    private OpsOverview.SystemStatusEnum resolveSystemStatus(BigDecimal errorRate, String syncStatus, int lowStock) {
        if (errorRate.compareTo(BigDecimal.valueOf(5)) > 0 || "FAILED".equals(syncStatus)) {
            return OpsOverview.SystemStatusEnum.CRITICAL;
        }
        if (errorRate.compareTo(BigDecimal.valueOf(1)) > 0 || lowStock > 10) {
            return OpsOverview.SystemStatusEnum.ATTENTION;
        }
        return OpsOverview.SystemStatusEnum.OPERATIONAL;
    }

    private Integer queueDepth() {
        try {
            QueueInformation info = rabbitAdmin.getQueueInfo(RabbitConfig.OUTBOX_QUEUE);
            return info != null ? info.getMessageCount() : 0;
        } catch (Exception e) {
            return 0;
        }
    }
}
