
package com.stockwise.inventory.repository.projection;

public interface StockSummaryProjection {

    String getProductSku();

    Integer getCurrentQuantity();

    Long getTotalStockIn();

    Long getTotalStockOut();
}