package com.tradesystem.repository;

import com.tradesystem.entity.PositionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PositionRepository extends JpaRepository<PositionEntity, String> {
}

