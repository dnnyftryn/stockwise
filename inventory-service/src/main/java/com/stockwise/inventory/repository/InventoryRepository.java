
package com.stockwise.inventory.repository;

import java.util.List;
import java.util.Optional;

import com.stockwise.inventory.entity.Inventory;
import com.stockwise.inventory.repository.projection.StockSummaryProjection;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface InventoryRepository extends JpaRepository<Inventory, Long> {

    Optional<Inventory> findByProductSku(String productSku);

    boolean existsByProductSku(String productSku);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT i
            FROM Inventory i
            WHERE i.productSku = :productSku
            """)
    Optional<Inventory> findByProductSkuForUpdate(
            @Param("productSku") String productSku);

    @Query(value = """
            WITH movement_summary AS (
                SELECT
                    product_sku,
                    SUM(
                        CASE
                            WHEN movement_type = 'IN' THEN quantity
                            ELSE 0
                        END
                    ) AS total_stock_in,
                    SUM(
                        CASE
                            WHEN movement_type = 'OUT' THEN quantity
                            ELSE 0
                        END
                    ) AS total_stock_out
                FROM stock_movements
                GROUP BY product_sku
            )
            SELECT
                i.product_sku AS "productSku",
                i.quantity AS "currentQuantity",
                COALESCE(ms.total_stock_in, 0) AS "totalStockIn",
                COALESCE(ms.total_stock_out, 0) AS "totalStockOut"
            FROM inventories i
            LEFT JOIN movement_summary ms
                ON i.product_sku = ms.product_sku
            WHERE i.quantity <= :threshold
            ORDER BY i.quantity ASC
            """, nativeQuery = true)
    List<StockSummaryProjection> findLowStockSummary(
            @Param("threshold") Integer threshold);
}
