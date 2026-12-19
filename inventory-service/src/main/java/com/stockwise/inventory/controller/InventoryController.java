
package com.stockwise.inventory.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import org.springframework.validation.annotation.Validated;
import jakarta.validation.Valid;

import com.stockwise.inventory.dto.ApiResponse;
import com.stockwise.inventory.dto.InventoryRequest;
import com.stockwise.inventory.dto.InventoryResponse;
import com.stockwise.inventory.dto.StockMovementResponse;
import com.stockwise.inventory.dto.StockQuantityRequest;
import com.stockwise.inventory.dto.StockSummaryResponse;
import com.stockwise.inventory.service.InventoryService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/inventory")
@Validated
@Tag(name = "Inventory Management", description = "Inventory and stock movement management APIs")
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @PostMapping
    @Operation(
        summary = "Create inventory",
        description = "Create a new inventory record with an initial stock quantity"
    )
    public ResponseEntity<ApiResponse<InventoryResponse>> createInventory(
            @Valid @RequestBody InventoryRequest request) {

        InventoryResponse response = inventoryService.createInventory(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success(
                        "Inventory created successfully",
                        response
                ));
    }

    @GetMapping
    @Operation(
        summary = "Get all inventory",
        description = "Retrieve all inventory records"
    )
    public ResponseEntity<ApiResponse<List<InventoryResponse>>> getAllInventory() {

        List<InventoryResponse> response = inventoryService.getAllInventory();

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Inventory retrieved successfully",
                        response
                )
        );
    }

    @GetMapping("/{sku}")
    @Operation(
        summary = "Get inventory by SKU",
        description = "Retrieve inventory details using product SKU"
    )
    public ResponseEntity<ApiResponse<InventoryResponse>> getInventoryBySku(
            @Parameter(description = "Product SKU")
            @PathVariable String sku) {

        InventoryResponse response = inventoryService.getInventoryBySku(sku);

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Inventory retrieved successfully",
                        response
                )
        );
    }

    @PostMapping("/{sku}/stock-in")
    @Operation(
        summary = "Add stock",
        description = "Increase inventory quantity and record stock movement"
    )
    public ResponseEntity<ApiResponse<InventoryResponse>> addStock(
            @Parameter(description = "Product SKU")
            @PathVariable String sku,
            @Valid @RequestBody StockQuantityRequest request) {

        InventoryResponse response = inventoryService.addStock(sku, request);

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Stock added successfully",
                        response
                )
        );
    }

    @PostMapping("/{sku}/stock-out")
    @Operation(
        summary = "Reduce stock",
        description = "Decrease inventory quantity and record stock movement"
    )
    public ResponseEntity<ApiResponse<InventoryResponse>> reduceStock(
            @Parameter(description = "Product SKU")
            @PathVariable String sku,
            @Valid @RequestBody StockQuantityRequest request) {

        InventoryResponse response = inventoryService.reduceStock(sku, request);

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Stock reduced successfully",
                        response
                )
        );
    }

    @GetMapping("/{sku}/history")
    @Operation(
        summary = "Get stock movement history",
        description = "Retrieve stock movement history for a product"
    )
    public ResponseEntity<ApiResponse<List<StockMovementResponse>>> getStockHistory(
            @Parameter(description = "Product SKU")
            @PathVariable String sku) {

        List<StockMovementResponse> response = inventoryService.getStockHistory(sku);

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Stock movement history retrieved successfully",
                        response
                )
        );
    }

    @GetMapping("/low-stock")
    @Operation(
        summary = "Get low stock inventory",
        description = "Retrieve inventory with quantity at or below the configured threshold"
    )
    public ResponseEntity<ApiResponse<List<StockSummaryResponse>>> getLowStockSummary() {

        List<StockSummaryResponse> response = inventoryService.getLowStockSummary();

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Low stock inventory retrieved successfully",
                        response
                )
        );
    }

    @GetMapping("/distribution")
    @Operation(
        summary = "Get stock distribution",
        description = "Retrieve inventory distribution grouped by stock status"
    )
    public ResponseEntity<ApiResponse<Map<String, Long>>> getStockDistribution() {

        Map<String, Long> response = inventoryService.getStockDistribution();

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Stock distribution retrieved successfully",
                        response
                )
        );
    }
}
