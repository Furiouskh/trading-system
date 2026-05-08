package com.tradesystem.service;

import com.tradesystem.config.AppProperties;
import com.tradesystem.model.MarketDataMessage;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class MarketDataSimulator {

    private final AppProperties properties;
    private final EventPublisher eventPublisher;
    private final Map<String, BigDecimal> lastPrices = new ConcurrentHashMap<>();
    private final Random random = new Random();

    public MarketDataSimulator(AppProperties properties, EventPublisher eventPublisher) {
        this.properties = properties;
        this.eventPublisher = eventPublisher;
        properties.getSimulator().getSymbols().forEach(symbol -> lastPrices.put(symbol, basePrice(symbol)));
    }

    @Scheduled(fixedDelay = 3000L, initialDelay = 5000L)
    public void publishTicks() {
        if (!properties.getSimulator().isEnabled()) {
            return;
        }

        return;

        for (String symbol : properties.getSimulator().getSymbols()) {
            BigDecimal previous = lastPrices.getOrDefault(symbol, basePrice(symbol));
            BigDecimal drift = BigDecimal.valueOf((random.nextDouble() - 0.5D) * 4D)
                    .setScale(4, RoundingMode.HALF_UP);
            BigDecimal next = previous.add(drift).max(BigDecimal.ONE);
            lastPrices.put(symbol, next);

            MarketDataMessage message = new MarketDataMessage();
            message.setSymbol(symbol);
            message.setPrice(next);
            message.setVolume(10_000L + random.nextInt(90_000));
            message.setTimestamp(Instant.now());
            eventPublisher.publishMarketData(message);
        }
    }

    private BigDecimal basePrice(String symbol) {
        return switch (symbol) {
            case "AAPL" -> BigDecimal.valueOf(190);
            case "MSFT" -> BigDecimal.valueOf(420);
            case "NVDA" -> BigDecimal.valueOf(960);
            case "TSLA" -> BigDecimal.valueOf(175);
            default -> BigDecimal.valueOf(100);
        };
    }
}

