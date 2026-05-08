package com.tradesystem.repository;

import com.tradesystem.entity.TradeOrderEntity;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TradeOrderRepository extends JpaRepository<TradeOrderEntity, UUID> {
}

