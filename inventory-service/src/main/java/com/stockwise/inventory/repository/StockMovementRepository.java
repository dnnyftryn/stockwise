
package com.stockwise.inventory.repository;

import java.util.List;

import com.stockwise.inventory.entity.StockMovement;

import org.springframework.data.jpa.repository.JpaRepository;

public interface StockMovementRepository
        extends JpaRepository<StockMovement, Long> {

    List<StockMovement> findByProductSkuOrderByCreatedAtDesc(
        String productSku
    );
}