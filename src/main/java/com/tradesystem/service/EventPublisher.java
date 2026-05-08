package com.tradesystem.service;

import com.tradesystem.config.AppProperties;
import com.tradesystem.model.BrokerOrderMessage;
import com.tradesystem.model.LiveUpdateMessage;
import com.tradesystem.model.MarketDataMessage;
import com.tradesystem.model.PositionUpdateMessage;
import com.tradesystem.model.RiskDecisionMessage;
import com.tradesystem.model.TradingSignalMessage;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class EventPublisher {

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final AppProperties properties;

    public EventPublisher(KafkaTemplate<String, Object> kafkaTemplate, AppProperties properties) {
        this.kafkaTemplate = kafkaTemplate;
        this.properties = properties;
    }

    public void publishMarketData(MarketDataMessage message) {
        kafkaTemplate.send(properties.getTopics().getMarketData(), message.getSymbol(), message);
    }

    public void publishSignal(TradingSignalMessage message) {
        kafkaTemplate.send(properties.getTopics().getTradingSignals(), message.getSymbol(), message);
    }

    public void publishRiskDecision(RiskDecisionMessage message) {
        kafkaTemplate.send(properties.getTopics().getRiskChecks(), message.getSymbol(), message);
    }

    public void publishOrder(BrokerOrderMessage message) {
        kafkaTemplate.send(properties.getTopics().getBrokerOrders(), message.getSymbol(), message);
    }

    public void publishPositionUpdate(PositionUpdateMessage message) {
        kafkaTemplate.send(properties.getTopics().getPositionUpdates(), message.getSymbol(), message);
    }

    public void publishLiveUpdate(LiveUpdateMessage message) {
        kafkaTemplate.send(properties.getTopics().getLiveUpdates(), message.getKey(), message);
    }
}

