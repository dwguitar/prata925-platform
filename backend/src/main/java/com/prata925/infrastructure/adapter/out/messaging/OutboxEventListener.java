package com.prata925.infrastructure.adapter.out.messaging;

import com.prata925.application.service.MailNotificationService;
import com.prata925.infrastructure.config.RabbitConfig;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("!test")
public class OutboxEventListener {

    private static final Logger log = LoggerFactory.getLogger(OutboxEventListener.class);

    private final MailNotificationService mailNotificationService;

    public OutboxEventListener(MailNotificationService mailNotificationService) {
        this.mailNotificationService = mailNotificationService;
    }

    @RabbitListener(queues = RabbitConfig.OUTBOX_QUEUE)
    public void onOutboxEvent(Map<String, Object> payload) {
        log.info("Outbox event consumed: {}", payload);
        if ("order.paid".equals(payload.get("eventType"))) {
            mailNotificationService.sendOrderPaidNotification(
                    String.valueOf(payload.get("email")), String.valueOf(payload.get("orderId")));
        }
    }

    @RabbitListener(queues = RabbitConfig.ORDER_PAID_QUEUE)
    public void onOrderPaid(Map<String, Object> payload) {
        log.info("Order paid event: {}", payload);
        mailNotificationService.sendOrderPaidNotification(
                String.valueOf(payload.get("email")), String.valueOf(payload.get("orderId")));
    }
}
