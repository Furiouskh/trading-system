package com.tradesystem.api;

import com.tradesystem.entity.PositionEntity;
import com.tradesystem.entity.TradeOrderEntity;
import com.tradesystem.entity.TradeSignalEntity;
import com.tradesystem.repository.PositionRepository;
import com.tradesystem.repository.TradeOrderRepository;
import com.tradesystem.repository.TradeSignalRepository;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class TradingQueryController {

    private final PositionRepository positionRepository;
    private final TradeOrderRepository tradeOrderRepository;
    private final TradeSignalRepository tradeSignalRepository;

    public TradingQueryController(PositionRepository positionRepository,
                                  TradeOrderRepository tradeOrderRepository,
                                  TradeSignalRepository tradeSignalRepository) {
        this.positionRepository = positionRepository;
        this.tradeOrderRepository = tradeOrderRepository;
        this.tradeSignalRepository = tradeSignalRepository;
    }

    @GetMapping("/positions")
    public List<PositionEntity> positions() {
        return positionRepository.findAll();
    }

    @GetMapping("/orders")
    public List<TradeOrderEntity> orders() {
        return tradeOrderRepository.findAll();
    }

    @GetMapping("/signals")
    public List<TradeSignalEntity> signals() {
        return tradeSignalRepository.findAll();
    }
}

