package com.tradesystem.service;

import com.tradesystem.config.AppProperties;
import com.tradesystem.domain.RiskStatus;
import com.tradesystem.domain.Side;
import com.tradesystem.entity.PositionEntity;
import com.tradesystem.model.RiskDecisionMessage;
import com.tradesystem.model.TradingSignalMessage;
import com.tradesystem.repository.PositionRepository;
import java.math.BigDecimal;
import java.time.Instant;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class RiskService {

    private static final String POSITION_CACHE = "positions:net";

    private final AppProperties properties;
    private final PositionRepository positionRepository;
    private final StringRedisTemplate redisTemplate;

    public RiskService(AppProperties properties,
                       PositionRepository positionRepository,
                       StringRedisTemplate redisTemplate) {
        this.properties = properties;
        this.positionRepository = positionRepository;
        this.redisTemplate = redisTemplate;
    }

    public RiskDecisionMessage evaluate(TradingSignalMessage signal) {
        BigDecimal notional = signal.getPrice().multiply(BigDecimal.valueOf(signal.getQuantity()));
        int currentNet = getNetPosition(signal.getSymbol());
        int signedQuantity = signal.getSide() == Side.BUY ? signal.getQuantity() : -signal.getQuantity();
        int projectedNet = currentNet + signedQuantity;

        RiskDecisionMessage decision = new RiskDecisionMessage();
        decision.setSignalId(signal.getSignalId());
        decision.setSymbol(signal.getSymbol());
        decision.setSide(signal.getSide().name());
        decision.setQuantity(signal.getQuantity());
        decision.setPrice(signal.getPrice());
        decision.setDecidedAt(Instant.now());

        if (signal.getQuantity() > properties.getRisk().getMaxOrderQuantity()) {
            return reject(decision, "Quantity exceeds max-order-quantity");
        }
        if (notional.compareTo(properties.getRisk().getMaxNotional()) > 0) {
            return reject(decision, "Notional exceeds max-notional");
        }
        if (Math.abs(projectedNet) > properties.getRisk().getMaxNetPosition()) {
            return reject(decision, "Projected position exceeds max-net-position");
        }

        decision.setRiskStatus(RiskStatus.APPROVED);
        decision.setReason("Risk approved");
        return decision;
    }

    private RiskDecisionMessage reject(RiskDecisionMessage decision, String reason) {
        decision.setRiskStatus(RiskStatus.REJECTED);
        decision.setReason(reason);
        return decision;
    }

    public int getNetPosition(String symbol) {
        Object cached = redisTemplate.opsForHash().get(POSITION_CACHE, symbol);
        if (cached != null) {
            return Integer.parseInt(cached.toString());
        }
        return positionRepository.findById(symbol)
                .map(PositionEntity::getNetQuantity)
                .orElse(0);
    }
}

