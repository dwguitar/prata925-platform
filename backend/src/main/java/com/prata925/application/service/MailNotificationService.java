package com.prata925.application.service;

import com.prata925.infrastructure.config.AppProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class MailNotificationService {

    private static final Logger log = LoggerFactory.getLogger(MailNotificationService.class);

    private final JavaMailSender mailSender;
    private final AppProperties appProperties;

    public MailNotificationService(JavaMailSender mailSender, AppProperties appProperties) {
        this.mailSender = mailSender;
        this.appProperties = appProperties;
    }

    public void sendOrderPaidNotification(String email, String orderId) {
        String from = appProperties.mail() != null ? appProperties.mail().from() : "no-reply@prata925.local";
        String delivery = appProperties.mail() != null ? appProperties.mail().delivery() : "log";
        String subject = "Pedido pago — Prata 925";
        String body = "Seu pedido " + orderId + " foi confirmado. Obrigado por comprar na Prata 925!";
        if ("log".equalsIgnoreCase(delivery)) {
            log.info("MAIL [{}] to={} subject={} body={}", delivery, email, subject, body);
            return;
        }
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(email);
        message.setSubject(subject);
        message.setText(body);
        mailSender.send(message);
    }
}
