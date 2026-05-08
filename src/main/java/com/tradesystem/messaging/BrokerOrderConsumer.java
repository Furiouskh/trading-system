package com.tradesystem.messaging;

import com.tradesystem.model.BrokerOrderMessage;
import com.tradesystem.model.LiveUpdateMessage;
import com.tradesystem.model.PositionUpdateMessage;
import com.tradesystem.service.EventPublisher;
import com.tradesystem.service.OrderService;
import com.tradesystem.service.PositionService;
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
public class BrokerOrderConsumer {

    private static final Logger log = LoggerFactory.getLogger(BrokerOrderConsumer.class);

    private final PositionService positionService;
    private final OrderService orderService;
    private final EventPublisher eventPublisher;

    public BrokerOrderConsumer(PositionService positionService,
                               OrderService orderService,
                               EventPublisher eventPublisher) {
        this.positionService = positionService;
        this.orderService = orderService;
        this.eventPublisher = eventPublisher;
    }

    @RetryableTopic(attempts = "3", kafkaTemplate = "kafkaTemplate",
            topicSuffixingStrategy = TopicSuffixingStrategy.SUFFIX_WITH_INDEX_VALUE)
    @KafkaListener(topics = "${app.topics.broker-orders}", groupId = "broker-order-consumer")
    public void consume(BrokerOrderMessage message) {
        PositionUpdateMessage update = positionService.applyFill(message);
        orderService.markFilled(message.getOrderId());
        eventPublisher.publishPositionUpdate(update);
        eventPublisher.publishLiveUpdate(new LiveUpdateMessage(
                "POSITION",
                update.getSymbol(),
                "Position updated to net=" + update.getNetQuantity() + " avg=" + update.getAveragePrice(),
                Instant.now()));
    }

    @DltHandler
    public void handleDlt(BrokerOrderMessage message,
                          @Header(KafkaHeaders.RECEIVED_TOPIC) String topic) {
        log.error("Broker order routed to DLT topic={}", topic);
        eventPublisher.publishLiveUpdate(new LiveUpdateMessage(
                "DLQ",
                message.getSymbol(),
                "Broker order failed and moved to " + topic,
                Instant.now()));
    }
}

