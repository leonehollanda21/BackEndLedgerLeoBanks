package com.leobanksledger.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;


@Configuration
public class RabbitMQConfig {

    @Value("${ledger.rabbitmq.exchange}")
    private String exchange;

    @Value("${ledger.rabbitmq.routing-key.balance-updated}")
    private String balanceUpdatedKey;

    @Value("${ledger.rabbitmq.routing-key.transaction-rejected}")
    private String transactionRejectedKey;


    @Bean
    public TopicExchange ledgerExchange() {
        return ExchangeBuilder
                .topicExchange(exchange)
                .durable(true)
                .build();
    }


    @Bean
    public Queue balanceUpdatedQueue() {
        return QueueBuilder
                .durable("ledger.balance.updated.queue")
                .withArgument("x-dead-letter-exchange", exchange + ".dlx")
                .build();
    }

    @Bean
    public Queue transactionRejectedQueue() {
        return QueueBuilder
                .durable("ledger.transaction.rejected.queue")
                .withArgument("x-dead-letter-exchange", exchange + ".dlx")
                .build();
    }


    @Bean
    public Binding balanceUpdatedBinding() {
        return BindingBuilder
                .bind(balanceUpdatedQueue())
                .to(ledgerExchange())
                .with(balanceUpdatedKey);
    }

    @Bean
    public Binding transactionRejectedBinding() {
        return BindingBuilder
                .bind(transactionRejectedQueue())
                .to(ledgerExchange())
                .with(transactionRejectedKey);
    }


    @Bean
    public MessageConverter jsonMessageConverter(com.fasterxml.jackson.databind.ObjectMapper objectMapper) {
        return new Jackson2JsonMessageConverter(objectMapper);
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory, MessageConverter jsonMessageConverter) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(jsonMessageConverter);
        template.setMandatory(true);
        return template;
    }
}
