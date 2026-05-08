package com.tradesystem.service;

import com.tradesystem.config.AppProperties;
import com.tradesystem.domain.Side;
import com.tradesystem.domain.SignalStatus;
import com.tradesystem.entity.TradeSignalEntity;
import com.tradesystem.model.MarketDataMessage;
import com.tradesystem.model.TradingSignalMessage;
import com.tradesystem.repository.TradeSignalRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Service;

@Service
public class StrategyService {

    private final AppProperties properties;
    private final TradeSignalRepository tradeSignalRepository;
    private final Map<String, BigDecimal> lastPrices = new ConcurrentHashMap<>();

    public StrategyService(AppProperties properties, TradeSignalRepository tradeSignalRepository) {
        this.properties = properties;
        this.tradeSignalRepository = tradeSignalRepository;
    }

    public Optional<TradingSignalMessage> evaluate(MarketDataMessage marketData) {
        BigDecimal previous = lastPrices.put(marketData.getSymbol(), marketData.getPrice());
        if (previous == null || BigDecimal.ZERO.compareTo(previous) == 0) {
            return Optional.empty();
        }

        BigDecimal momentumPct = marketData.getPrice()
                .subtract(previous)
                .divide(previous, 6, RoundingMode.HALF_UP)
                .multiply(BigDecimal.valueOf(100));

        Side side = null;
        if (momentumPct.compareTo(properties.getStrategy().getBuyThresholdPct()) >= 0) {
            side = Side.BUY;
        } else if (momentumPct.compareTo(properties.getStrategy().getSellThresholdPct()) <= 0) {
            side = Side.SELL;
        }

        if (side == null) {
            return Optional.empty();
        }

        TradingSignalMessage signal = new TradingSignalMessage();
        signal.setSignalId(UUID.randomUUID());
        signal.setSymbol(marketData.getSymbol());
        signal.setSide(side);
        signal.setQuantity(properties.getStrategy().getDefaultOrderQuantity());
        signal.setPrice(marketData.getPrice());
        signal.setMomentumPct(momentumPct.setScale(4, RoundingMode.HALF_UP));
        signal.setCreatedAt(Instant.now());

        TradeSignalEntity entity = new TradeSignalEntity();
        entity.setId(signal.getSignalId());
        entity.setSymbol(signal.getSymbol());
        entity.setSide(signal.getSide());
        entity.setQuantity(signal.getQuantity());
        entity.setPrice(signal.getPrice());
        entity.setMomentumPct(signal.getMomentumPct());
        entity.setStatus(SignalStatus.CREATED);
        entity.setCreatedAt(signal.getCreatedAt());
        tradeSignalRepository.save(entity);

        return Optional.of(signal);
    }

    public void markApproved(UUID signalId) {
        tradeSignalRepository.findById(signalId).ifPresent(signal -> {
            signal.setStatus(SignalStatus.APPROVED);
            tradeSignalRepository.save(signal);
        });
    }

    public void markRejected(UUID signalId) {
        tradeSignalRepository.findById(signalId).ifPresent(signal -> {
            signal.setStatus(SignalStatus.REJECTED);
            tradeSignalRepository.save(signal);
        });
    }
}

