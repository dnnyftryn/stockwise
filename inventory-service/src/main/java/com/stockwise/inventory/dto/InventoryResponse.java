
package com.stockwise.inventory.dto;

import java.time.LocalDateTime;

public class InventoryResponse {

    private Long id;
    private String productSku;
    private Integer quantity;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public InventoryResponse(
            Long id,
            String productSku,
            Integer quantity,
            LocalDateTime createdAt,
            LocalDateTime updatedAt) {

        this.id = id;
        this.productSku = productSku;
        this.quantity = quantity;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Long getId() {
        return id;
    }

    public String getProductSku() {
        return productSku;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
