package com.tradesystem.api;

import com.tradesystem.model.MarketDataMessage;
import com.tradesystem.service.EventPublisher;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/market-data")
public class MarketDataController {

    private final EventPublisher eventPublisher;

    public MarketDataController(EventPublisher eventPublisher) {
        this.eventPublisher = eventPublisher;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    public void publish(@Valid @RequestBody MarketDataMessage message) {
        System.out.println("Received market data: " + message.getSymbol() + " @ " + message.getPrice());
        eventPublisher.publishMarketData(message);
    }
}

