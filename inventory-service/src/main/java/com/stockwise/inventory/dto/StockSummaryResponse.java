
package com.stockwise.inventory.dto;

public class StockSummaryResponse {

    private String productSku;
    private Integer currentQuantity;
    private Long totalStockIn;
    private Long totalStockOut;

    public StockSummaryResponse(
            String productSku,
            Integer currentQuantity,
            Long totalStockIn,
            Long totalStockOut) {

        this.productSku = productSku;
        this.currentQuantity = currentQuantity;
        this.totalStockIn = totalStockIn;
        this.totalStockOut = totalStockOut;
    }

    public String getProductSku() {
        return productSku;
    }

    public Integer getCurrentQuantity() {
        return currentQuantity;
    }

    public Long getTotalStockIn() {
        return totalStockIn;
    }

    public Long getTotalStockOut() {
        return totalStockOut;
    }
}
