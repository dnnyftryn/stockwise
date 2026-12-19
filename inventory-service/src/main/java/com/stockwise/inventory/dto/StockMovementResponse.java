
package com.stockwise.inventory.dto;

import java.time.LocalDateTime;

import com.stockwise.inventory.enums.MovementType;

public class StockMovementResponse {

    private Long id;
    private String productSku;
    private MovementType movementType;
    private Integer quantity;
    private String note;
    private LocalDateTime createdAt;

    public StockMovementResponse(
            Long id,
            String productSku,
            MovementType movementType,
            Integer quantity,
            String note,
            LocalDateTime createdAt) {

        this.id = id;
        this.productSku = productSku;
        this.movementType = movementType;
        this.quantity = quantity;
        this.note = note;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public String getProductSku() {
        return productSku;
    }

    public MovementType getMovementType() {
        return movementType;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public String getNote() {
        return note;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
