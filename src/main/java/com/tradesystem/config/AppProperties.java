package com.tradesystem.config;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "app")
public class AppProperties {

    @NotNull
    private Topics topics = new Topics();

    @NotNull
    private Risk risk = new Risk();

    @NotNull
    private Strategy strategy = new Strategy();

    @NotNull
    private Simulator simulator = new Simulator();

    public Topics getTopics() {
        return topics;
    }

    public void setTopics(Topics topics) {
        this.topics = topics;
    }

    public Risk getRisk() {
        return risk;
    }

    public void setRisk(Risk risk) {
        this.risk = risk;
    }

    public Strategy getStrategy() {
        return strategy;
    }

    public void setStrategy(Strategy strategy) {
        this.strategy = strategy;
    }

    public Simulator getSimulator() {
        return simulator;
    }

    public void setSimulator(Simulator simulator) {
        this.simulator = simulator;
    }

    public static class Topics {
        @NotBlank
        private String marketData;
        @NotBlank
        private String tradingSignals;
        @NotBlank
        private String riskChecks;
        @NotBlank
        private String brokerOrders;
        @NotBlank
        private String positionUpdates;
        @NotBlank
        private String liveUpdates;

        public String getMarketData() {
            return marketData;
        }

        public void setMarketData(String marketData) {
            this.marketData = marketData;
        }

        public String getTradingSignals() {
            return tradingSignals;
        }

        public void setTradingSignals(String tradingSignals) {
            this.tradingSignals = tradingSignals;
        }

        public String getRiskChecks() {
            return riskChecks;
        }

        public void setRiskChecks(String riskChecks) {
            this.riskChecks = riskChecks;
        }

        public String getBrokerOrders() {
            return brokerOrders;
        }

        public void setBrokerOrders(String brokerOrders) {
            this.brokerOrders = brokerOrders;
        }

        public String getPositionUpdates() {
            return positionUpdates;
        }

        public void setPositionUpdates(String positionUpdates) {
            this.positionUpdates = positionUpdates;
        }

        public String getLiveUpdates() {
            return liveUpdates;
        }

        public void setLiveUpdates(String liveUpdates) {
            this.liveUpdates = liveUpdates;
        }
    }

    public static class Risk {
        @NotNull
        private Integer maxOrderQuantity;
        @NotNull
        private BigDecimal maxNotional;
        @NotNull
        private Integer maxNetPosition;

        public Integer getMaxOrderQuantity() {
            return maxOrderQuantity;
        }

        public void setMaxOrderQuantity(Integer maxOrderQuantity) {
            this.maxOrderQuantity = maxOrderQuantity;
        }

        public BigDecimal getMaxNotional() {
            return maxNotional;
        }

        public void setMaxNotional(BigDecimal maxNotional) {
            this.maxNotional = maxNotional;
        }

        public Integer getMaxNetPosition() {
            return maxNetPosition;
        }

        public void setMaxNetPosition(Integer maxNetPosition) {
            this.maxNetPosition = maxNetPosition;
        }
    }

    public static class Strategy {
        @NotNull
        private BigDecimal buyThresholdPct;
        @NotNull
        private BigDecimal sellThresholdPct;
        @NotNull
        private Integer defaultOrderQuantity;

        public BigDecimal getBuyThresholdPct() {
            return buyThresholdPct;
        }

        public void setBuyThresholdPct(BigDecimal buyThresholdPct) {
            this.buyThresholdPct = buyThresholdPct;
        }

        public BigDecimal getSellThresholdPct() {
            return sellThresholdPct;
        }

        public void setSellThresholdPct(BigDecimal sellThresholdPct) {
            this.sellThresholdPct = sellThresholdPct;
        }

        public Integer getDefaultOrderQuantity() {
            return defaultOrderQuantity;
        }

        public void setDefaultOrderQuantity(Integer defaultOrderQuantity) {
            this.defaultOrderQuantity = defaultOrderQuantity;
        }
    }

    public static class Simulator {
        private boolean enabled;
        @NotEmpty
        private List<String> symbols = List.of();

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public List<String> getSymbols() {
            return symbols;
        }

        public void setSymbols(List<String> symbols) {
            this.symbols = symbols;
        }
    }
}

