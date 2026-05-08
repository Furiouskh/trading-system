package com.tradesystem.service;

import com.tradesystem.domain.Side;
import com.tradesystem.entity.PositionEntity;
import com.tradesystem.model.BrokerOrderMessage;
import com.tradesystem.model.PositionUpdateMessage;
import com.tradesystem.repository.PositionRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class PositionService {

    private static final String POSITION_CACHE = "positions:net";

    private final PositionRepository positionRepository;
    private final StringRedisTemplate redisTemplate;

    public PositionService(PositionRepository positionRepository, StringRedisTemplate redisTemplate) {
        this.positionRepository = positionRepository;
        this.redisTemplate = redisTemplate;
    }

    public PositionUpdateMessage applyFill(BrokerOrderMessage order) {
        PositionEntity position = positionRepository.findById(order.getSymbol())
                .orElseGet(() -> {
                    PositionEntity entity = new PositionEntity();
                    entity.setSymbol(order.getSymbol());
                    entity.setNetQuantity(0);
                    entity.setAveragePrice(BigDecimal.ZERO.setScale(4, RoundingMode.HALF_UP));
                    entity.setUpdatedAt(Instant.now());
                    return entity;
                });

        int delta = order.getSide() == Side.BUY ? order.getQuantity() : -order.getQuantity();
        int newNetQuantity = position.getNetQuantity() + delta;

        BigDecimal grossExisting = position.getAveragePrice().multiply(BigDecimal.valueOf(position.getNetQuantity()));
        BigDecimal grossIncoming = order.getLimitPrice().multiply(BigDecimal.valueOf(delta));
        BigDecimal averagePrice = newNetQuantity == 0
                ? BigDecimal.ZERO.setScale(4, RoundingMode.HALF_UP)
                : grossExisting.add(grossIncoming)
                    .divide(BigDecimal.valueOf(newNetQuantity), 4, RoundingMode.HALF_UP);

        position.setNetQuantity(newNetQuantity);
        position.setAveragePrice(averagePrice);
        position.setUpdatedAt(Instant.now());
        positionRepository.save(position);
        redisTemplate.opsForHash().put(POSITION_CACHE, order.getSymbol(), Integer.toString(newNetQuantity));

        PositionUpdateMessage update = new PositionUpdateMessage();
        update.setOrderId(order.getOrderId());
        update.setSymbol(order.getSymbol());
        update.setSide(order.getSide());
        update.setExecutedQuantity(order.getQuantity());
        update.setExecutionPrice(order.getLimitPrice());
        update.setNetQuantity(position.getNetQuantity());
        update.setAveragePrice(position.getAveragePrice());
        update.setUpdatedAt(position.getUpdatedAt());
        return update;
    }
}

