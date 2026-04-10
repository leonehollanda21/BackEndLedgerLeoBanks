package com.leobanksledger.messaging.consumer;

import com.leobanksledger.dto.event.OrderCreatedEvent;
import com.leobanksledger.dto.event.OrderProcessedEvent;
import com.leobanksledger.service.EventPublisherService;
import com.leobanksledger.service.TransactionService;
import com.leobanksledger.exception.AccountNotFoundException;
import com.leobanksledger.exception.AccountBlockedException;
import com.leobanksledger.exception.InsufficientFundsException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderEventConsumer {

    private final TransactionService transactionService;
    private final EventPublisherService eventPublisherService;

    @RabbitListener(queues = "${oms.rabbitmq.queue.order-created}")
    public void consumeOrderCreated(OrderCreatedEvent event) {
        log.info("Recebido OrderCreatedEvent do OMS: orderId={} | accountId={} | type={} | amount={}",
                event.orderId(), event.accountId(), event.orderType(), event.totalAmount());

        try {
            if ("BUY".equalsIgnoreCase(event.orderType())) {
                transactionService.processOrderPayment(event.accountId(), event.totalAmount(), event.orderId());
            }
            
            // Para SELL nós poderíamos creditar, mas em muitos fluxos de liquidação,
            // a grana só cai em D+2. Vou simplificar e sempre enviar CONFIRMED se for SELL.
            // Para o escopo deste projeto, assumiremos o débito imediato de BUY.
            
            OrderProcessedEvent reply = new OrderProcessedEvent(event.orderId(), event.accountId(), "CONFIRMED");
            eventPublisherService.publishOrderProcessed(reply);

        } catch (AccountNotFoundException | AccountBlockedException | InsufficientFundsException ex) {
            log.warn("Processamento da ordem rejeitado: orderId={} | erro={}", event.orderId(), ex.getMessage());
            OrderProcessedEvent reply = new OrderProcessedEvent(event.orderId(), event.accountId(), "REJECTED");
            eventPublisherService.publishOrderProcessed(reply);

        } catch (Exception ex) {
            log.error("Erro inesperado processando a ordem: orderId={} | erro={}", event.orderId(), ex.getMessage(), ex);
            // Poderia usar dead letter queue ou enviar REJECTED. Vou enviar REJECTED para o OMS não ficar travado.
            OrderProcessedEvent reply = new OrderProcessedEvent(event.orderId(), event.accountId(), "REJECTED");
            eventPublisherService.publishOrderProcessed(reply);
        }
    }
}
