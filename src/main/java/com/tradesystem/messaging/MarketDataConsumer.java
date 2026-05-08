package com.tradesystem.messaging;

import com.tradesystem.model.LiveUpdateMessage;
import com.tradesystem.model.MarketDataMessage;
import com.tradesystem.service.EventPublisher;
import com.tradesystem.service.StrategyService;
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
public class MarketDataConsumer {

    private static final Logger log = LoggerFactory.getLogger(MarketDataConsumer.class);

    private final StrategyService strategyService;
    private final EventPublisher eventPublisher;

    public MarketDataConsumer(StrategyService strategyService, EventPublisher eventPublisher) {
        this.strategyService = strategyService;
        this.eventPublisher = eventPublisher;
    }

    @RetryableTopic(attempts = "3", kafkaTemplate = "kafkaTemplate",
            topicSuffixingStrategy = TopicSuffixingStrategy.SUFFIX_WITH_INDEX_VALUE)
    @KafkaListener(topics = "${app.topics.market-data}", groupId = "market-data-consumer")
    public void consume(MarketDataMessage message) {
        eventPublisher.publishLiveUpdate(new LiveUpdateMessage(
                "MARKET_DATA",
                message.getSymbol(),
                "Market data received for " + message.getSymbol() + " @ " + message.getPrice(),
                Instant.now()));

        strategyService.evaluate(message).ifPresent(signal -> {
            eventPublisher.publishSignal(signal);
            eventPublisher.publishLiveUpdate(new LiveUpdateMessage(
                    "SIGNAL_CREATED",
                    signal.getSymbol(),
                    signal.getSide() + " signal created with momentum " + signal.getMomentumPct() + "%",
                    Instant.now()));
        });
    }

    @DltHandler
    public void handleDlt(MarketDataMessage message,
                          @Header(KafkaHeaders.RECEIVED_TOPIC) String topic) {
        log.error("Market data message routed to DLT topic={}", topic);
        eventPublisher.publishLiveUpdate(new LiveUpdateMessage(
                "DLQ",
                message.getSymbol(),
                "Market data failed and moved to " + topic,
                Instant.now()));
    }
}

