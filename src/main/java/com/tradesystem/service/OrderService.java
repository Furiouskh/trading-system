package com.tradesystem.service;

import com.tradesystem.domain.OrderStatus;
import com.tradesystem.domain.Side;
import com.tradesystem.entity.TradeOrderEntity;
import com.tradesystem.model.BrokerOrderMessage;
import com.tradesystem.model.RiskDecisionMessage;
import com.tradesystem.repository.TradeOrderRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class OrderService {

    private final TradeOrderRepository tradeOrderRepository;

    public OrderService(TradeOrderRepository tradeOrderRepository) {
        this.tradeOrderRepository = tradeOrderRepository;
    }

    public BrokerOrderMessage placeOrder(RiskDecisionMessage decision) {
        BrokerOrderMessage order = new BrokerOrderMessage();
        order.setOrderId(UUID.randomUUID());
        order.setSignalId(decision.getSignalId());
        order.setSymbol(decision.getSymbol());
        order.setSide(Side.valueOf(decision.getSide()));
        order.setQuantity(decision.getQuantity());
        order.setLimitPrice(decision.getPrice().setScale(4, RoundingMode.HALF_UP));
        order.setStatus(OrderStatus.ACCEPTED);
        order.setSubmittedAt(Instant.now());

        TradeOrderEntity entity = new TradeOrderEntity();
        entity.setId(order.getOrderId());
        entity.setSignalId(order.getSignalId());
        entity.setSymbol(order.getSymbol());
        entity.setSide(order.getSide());
        entity.setQuantity(order.getQuantity());
        entity.setLimitPrice(order.getLimitPrice());
        entity.setStatus(order.getStatus());
        entity.setCreatedAt(order.getSubmittedAt());
        tradeOrderRepository.save(entity);

        return order;
    }

    public void markFilled(UUID orderId) {
        tradeOrderRepository.findById(orderId).ifPresent(order -> {
            order.setStatus(OrderStatus.FILLED);
            tradeOrderRepository.save(order);
        });
    }
}

