package com.leobanksledger.service;

import com.leobanksledger.domain.event.LedgerEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class EventPublisherService {

    private final RabbitTemplate rabbitTemplate;

    @Value("${ledger.rabbitmq.exchange}")
    private String exchange;

    @Value("${ledger.rabbitmq.routing-key.balance-updated}")
    private String balanceUpdatedKey;

    @Value("${ledger.rabbitmq.routing-key.transaction-rejected}")
    private String transactionRejectedKey;

    @Value("${ledger.rabbitmq.routing-key.order-processed}")
    private String orderProcessedKey;

    public void publish(LedgerEvent event, String routingKey) {
        try {
            rabbitTemplate.convertAndSend(exchange, routingKey, event);
            log.info("Evento publicado: type={} | eventId={}", event.getEventType(), event.getEventId());
        } catch (Exception ex) {
            log.error("Falha ao publicar evento: type={} | eventId={} | erro={}",
                    event.getEventType(), event.getEventId(), ex.getMessage(), ex);
        }
    }

    public void publishBalanceUpdated(Object payload) {
        publish(LedgerEvent.balanceUpdated(payload), balanceUpdatedKey);
    }

    public void publishTransactionRejected(Object payload) {
        publish(LedgerEvent.transactionRejected(payload), transactionRejectedKey);
    }

    public void publishOrderProcessed(com.leobanksledger.dto.event.OrderProcessedEvent event) {
        try {
            rabbitTemplate.convertAndSend(exchange, orderProcessedKey, event);
            log.info("Evento OrderProcessedEvent publicado: orderId={} | status={}", event.orderId(), event.status());
        } catch (Exception ex) {
            log.error("Falha ao publicar OrderProcessedEvent: orderId={} | erro={}",
                    event.orderId(), ex.getMessage(), ex);
        }
    }
}
