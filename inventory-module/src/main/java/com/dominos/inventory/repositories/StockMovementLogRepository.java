package com.dominos.inventory.repositories;

import com.dominos.inventory.entities.StockMovementLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StockMovementLogRepository extends JpaRepository<StockMovementLog, Long> {

    List<StockMovementLog> findByVariantId(Long variantId);

    Page<StockMovementLog> findByVariantId(Long variantId, Pageable pageable);

    List<StockMovementLog> findByOperationType(String operationType);
}
