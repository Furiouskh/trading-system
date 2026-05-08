package com.tradesystem.messaging;

import com.tradesystem.domain.RiskStatus;
import com.tradesystem.model.BrokerOrderMessage;
import com.tradesystem.model.LiveUpdateMessage;
import com.tradesystem.model.RiskDecisionMessage;
import com.tradesystem.service.EventPublisher;
import com.tradesystem.service.OrderService;
import java.time.Instant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.DltHandler;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.annotation.RetryableTopic;
import org.springframework.kafka.retrytopic.TopicSuffixingStrategy;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

@Component
public class RiskDecisionConsumer {

    private static final Logger log = LoggerFactory.getLogger(RiskDecisionConsumer.class);

    private final OrderService orderService;
    private final EventPublisher eventPublisher;

    public RiskDecisionConsumer(OrderService orderService, EventPublisher eventPublisher) {
        this.orderService = orderService;
        this.eventPublisher = eventPublisher;
    }

    @RetryableTopic(attempts = "3", kafkaTemplate = "kafkaTemplate",
            topicSuffixingStrategy = TopicSuffixingStrategy.SUFFIX_WITH_INDEX_VALUE)
    @KafkaListener(topics = "${app.topics.risk-checks}", groupId = "risk-consumer")
    public void consume(RiskDecisionMessage message) {
        if (message.getRiskStatus() == RiskStatus.REJECTED) {
            eventPublisher.publishLiveUpdate(new LiveUpdateMessage(
                    "ORDER_REJECTED",
                    message.getSymbol(),
                    "Order blocked by risk: " + message.getReason(),
                    Instant.now()));
            return;
        }

        BrokerOrderMessage order = orderService.placeOrder(message);
        eventPublisher.publishOrder(order);
        eventPublisher.publishLiveUpdate(new LiveUpdateMessage(
                "ORDER_SUBMITTED",
                order.getSymbol(),
                "Broker order submitted " + order.getOrderId(),
                Instant.now()));
    }

    @DltHandler
    public void handleDlt(RiskDecisionMessage message,
                          @Header(KafkaHeaders.RECEIVED_TOPIC) String topic) {
        log.error("Risk decision routed to DLT topic={}", topic);
        eventPublisher.publishLiveUpdate(new LiveUpdateMessage(
                "DLQ",
                message.getSymbol(),
                "Risk decision failed and moved to " + topic,
                Instant.now()));
    }
}

