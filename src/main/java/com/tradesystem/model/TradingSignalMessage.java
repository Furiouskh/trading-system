package com.tradesystem.model;

import com.tradesystem.domain.Side;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public class TradingSignalMessage {

    private UUID signalId;
    private String symbol;
    private Side side;
    private Integer quantity;
    private BigDecimal price;
    private BigDecimal momentumPct;
    private Instant createdAt;

    public UUID getSignalId() {
        return signalId;
    }

    public void setSignalId(UUID signalId) {
        this.signalId = signalId;
    }

    public String getSymbol() {
        return symbol;
    }

    public void setSymbol(String symbol) {
        this.symbol = symbol;
    }

    public Side getSide() {
        return side;
    }

    public void setSide(Side side) {
        this.side = side;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public BigDecimal getMomentumPct() {
        return momentumPct;
    }

    public void setMomentumPct(BigDecimal momentumPct) {
        this.momentumPct = momentumPct;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}

