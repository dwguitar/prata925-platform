package com.prata925.infrastructure.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@EnableRabbit
@Profile("!test")
public class RabbitConfig {

    public static final String EXCHANGE = "prata925.events";
    public static final String CATALOG_SYNC_QUEUE = "catalog.sync";
    public static final String ORDER_PAID_QUEUE = "order.paid";
    public static final String OUTBOX_QUEUE = "outbox";

    @Bean
    DirectExchange prata925Exchange() {
        return new DirectExchange(EXCHANGE);
    }

    @Bean
    Queue catalogSyncQueue() {
        return QueueBuilder.durable(CATALOG_SYNC_QUEUE).build();
    }

    @Bean
    Queue orderPaidQueue() {
        return QueueBuilder.durable(ORDER_PAID_QUEUE).build();
    }

    @Bean
    Queue outboxQueue() {
        return QueueBuilder.durable(OUTBOX_QUEUE).build();
    }

    @Bean
    Binding catalogSyncBinding(Queue catalogSyncQueue, DirectExchange prata925Exchange) {
        return BindingBuilder.bind(catalogSyncQueue).to(prata925Exchange).with("catalog.sync");
    }

    @Bean
    Binding orderPaidBinding(Queue orderPaidQueue, DirectExchange prata925Exchange) {
        return BindingBuilder.bind(orderPaidQueue).to(prata925Exchange).with("order.paid");
    }

    @Bean
    Binding outboxBinding(Queue outboxQueue, DirectExchange prata925Exchange) {
        return BindingBuilder.bind(outboxQueue).to(prata925Exchange).with("outbox");
    }

    @Bean
    Jackson2JsonMessageConverter jackson2JsonMessageConverter(ObjectMapper objectMapper) {
        return new Jackson2JsonMessageConverter(objectMapper);
    }

    @Bean
    RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory, Jackson2JsonMessageConverter converter) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(converter);
        return template;
    }
}
