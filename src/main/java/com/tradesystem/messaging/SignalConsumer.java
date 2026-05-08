package com.tradesystem.messaging;

import com.tradesystem.domain.RiskStatus;
import com.tradesystem.model.LiveUpdateMessage;
import com.tradesystem.model.RiskDecisionMessage;
import com.tradesystem.model.TradingSignalMessage;
import com.tradesystem.service.EventPublisher;
import com.tradesystem.service.RiskService;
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
public class SignalConsumer {

    private static final Logger log = LoggerFactory.getLogger(SignalConsumer.class);

    private final RiskService riskService;
    private final StrategyService strategyService;
    private final EventPublisher eventPublisher;

    public SignalConsumer(RiskService riskService,
                          StrategyService strategyService,
                          EventPublisher eventPublisher) {
        this.riskService = riskService;
        this.strategyService = strategyService;
        this.eventPublisher = eventPublisher;
    }

    @RetryableTopic(attempts = "3", kafkaTemplate = "kafkaTemplate",
            topicSuffixingStrategy = TopicSuffixingStrategy.SUFFIX_WITH_INDEX_VALUE)
    @KafkaListener(topics = "${app.topics.trading-signals}", groupId = "signal-consumer")
    public void consume(TradingSignalMessage message) {
        RiskDecisionMessage decision = riskService.evaluate(message);
        if (decision.getRiskStatus() == RiskStatus.APPROVED) {
            strategyService.markApproved(message.getSignalId());
        } else {
            strategyService.markRejected(message.getSignalId());
        }

        eventPublisher.publishRiskDecision(decision);
        eventPublisher.publishLiveUpdate(new LiveUpdateMessage(
                "RISK",
                decision.getSymbol(),
                "Risk " + decision.getRiskStatus() + " for signal " + decision.getSignalId() + ": " + decision.getReason(),
                Instant.now()));
    }

    @DltHandler
    public void handleDlt(TradingSignalMessage message,
                          @Header(KafkaHeaders.RECEIVED_TOPIC) String topic) {
        log.error("Signal message routed to DLT topic={}", topic);
        eventPublisher.publishLiveUpdate(new LiveUpdateMessage(
                "DLQ",
                message.getSymbol(),
                "Signal failed and moved to " + topic,
                Instant.now()));
    }
}

