
package com.stockwise.inventory.service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.stockwise.inventory.dto.InventoryRequest;
import com.stockwise.inventory.dto.InventoryResponse;
import com.stockwise.inventory.dto.StockMovementResponse;
import com.stockwise.inventory.dto.StockQuantityRequest;
import com.stockwise.inventory.dto.StockSummaryResponse;

import com.stockwise.inventory.entity.Inventory;
import com.stockwise.inventory.entity.StockMovement;

import com.stockwise.inventory.enums.MovementType;

import com.stockwise.inventory.repository.InventoryRepository;
import com.stockwise.inventory.repository.StockMovementRepository;
import com.stockwise.inventory.repository.projection.StockSummaryProjection;

import com.stockwise.inventory.strategy.StockCalculationStrategy;

import com.stockwise.inventory.client.ProductClient;

@Service
@Transactional
public class InventoryService {

    private static final int LOW_STOCK_THRESHOLD = 10;

    private final InventoryRepository inventoryRepository;
    private final StockMovementRepository stockMovementRepository;
    private final StockCalculationStrategy stockCalculationStrategy;
    private final ProductClient productClient;

    public InventoryService(
            InventoryRepository inventoryRepository,
            StockMovementRepository stockMovementRepository,
            StockCalculationStrategy stockCalculationStrategy,
            ProductClient productClient) {

        this.inventoryRepository = inventoryRepository;
        this.stockMovementRepository = stockMovementRepository;
        this.stockCalculationStrategy = stockCalculationStrategy;
        this.productClient = productClient;
    }

    // Create Inventory
    public InventoryResponse createInventory(InventoryRequest request) {

        String productSku = request.getProductSku();

        // Validate product existence through Product Service
        if (!productClient.productExists(productSku)) {
            throw new IllegalArgumentException(
                    "Cannot create inventory: product with SKU "
                            + productSku + " does not exist.");
        }

        // Check duplicate inventory
        if (inventoryRepository.existsByProductSku(productSku)) {
            throw new IllegalStateException(
                    "Inventory already exists for SKU: " + productSku);
        }

        Inventory inventory = new Inventory();
        inventory.setProductSku(productSku);
        inventory.setQuantity(request.getQuantity());

        Inventory savedInventory = inventoryRepository.save(inventory);

        // Record initial stock movement
        if (savedInventory.getQuantity() > 0) {
            recordMovement(
                    productSku,
                    MovementType.IN,
                    savedInventory.getQuantity(),
                    "Initial stock");
        }

        return toResponse(savedInventory);
    }

    // Get All Inventory
    @Transactional(readOnly = true)
    public List<InventoryResponse> getAllInventory() {

        return inventoryRepository.findAll()
                .stream()
                .map(this::toInventoryResponse)
                .toList();
    }

    // Get Inventory By SKU
    @Transactional(readOnly = true)
    public InventoryResponse getInventoryBySku(String sku) {

        Inventory inventory = inventoryRepository.findByProductSku(sku)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Inventory not found for SKU: " + sku));

        return toInventoryResponse(inventory);
    }

    // Add Stock
    public InventoryResponse addStock(
            String sku,
            StockQuantityRequest request) {

        Inventory inventory = findInventoryForUpdate(sku);

        Integer newQuantity = stockCalculationStrategy.calculate(
                inventory.getQuantity(),
                request.getQuantity(),
                MovementType.IN);

        inventory.setQuantity(newQuantity);

        Inventory updatedInventory = inventoryRepository.save(inventory);

        recordMovement(
                sku,
                MovementType.IN,
                request.getQuantity(),
                request.getNote());

        return toInventoryResponse(updatedInventory);
    }

    // Reduce Stock
    public InventoryResponse reduceStock(
            String sku,
            StockQuantityRequest request) {

        Inventory inventory = findInventoryForUpdate(sku);

        Integer newQuantity = stockCalculationStrategy.calculate(
                inventory.getQuantity(),
                request.getQuantity(),
                MovementType.OUT);

        inventory.setQuantity(newQuantity);

        Inventory updatedInventory = inventoryRepository.save(inventory);

        recordMovement(
                sku,
                MovementType.OUT,
                request.getQuantity(),
                request.getNote());

        return toInventoryResponse(updatedInventory);
    }

    // Get Stock Movement History
    @Transactional(readOnly = true)
    public List<StockMovementResponse> getStockHistory(String sku) {

        if (!inventoryRepository.existsByProductSku(sku)) {
            throw new IllegalArgumentException(
                    "Inventory not found for SKU: " + sku);
        }

        return stockMovementRepository
                .findByProductSkuOrderByCreatedAtDesc(sku)
                .stream()
                .map(this::toMovementResponse)
                .toList();
    }

    // Get Low Stock Summary using Native SQL
    @Transactional(readOnly = true)
    public List<StockSummaryResponse> getLowStockSummary() {

        return inventoryRepository
                .findLowStockSummary(LOW_STOCK_THRESHOLD)
                .stream()
                .map(this::toSummaryResponse)
                .toList();
    }

    // Stock Distribution using Java Stream
    @Transactional(readOnly = true)
    public Map<String, Long> getStockDistribution() {

        return inventoryRepository.findAll()
                .stream()
                .collect(Collectors.groupingBy(
                        this::getStockStatus,
                        Collectors.counting()));
    }

    private String getStockStatus(Inventory inventory) {

        if (inventory.getQuantity() == 0) {
            return "OUT_OF_STOCK";
        }

        if (inventory.getQuantity() <= LOW_STOCK_THRESHOLD) {
            return "LOW_STOCK";
        }

        return "AVAILABLE";
    }

    // Find Inventory with Pessimistic Lock
    private Inventory findInventoryForUpdate(String sku) {

        return inventoryRepository.findByProductSkuForUpdate(sku)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Inventory not found for SKU: " + sku));
    }

    // Record Stock Movement
    private void recordMovement(
            String sku,
            MovementType movementType,
            Integer quantity,
            String note) {

        StockMovement movement = new StockMovement();

        movement.setProductSku(sku);
        movement.setMovementType(movementType);
        movement.setQuantity(quantity);
        movement.setNote(note);

        stockMovementRepository.save(movement);
    }

    // Entity to Inventory Response
    private InventoryResponse toInventoryResponse(Inventory inventory) {

        return new InventoryResponse(
                inventory.getId(),
                inventory.getProductSku(),
                inventory.getQuantity(),
                inventory.getCreatedAt(),
                inventory.getUpdatedAt());
    }

    // Entity to Movement Response
    private StockMovementResponse toMovementResponse(
            StockMovement movement) {

        return new StockMovementResponse(
                movement.getId(),
                movement.getProductSku(),
                movement.getMovementType(),
                movement.getQuantity(),
                movement.getNote(),
                movement.getCreatedAt());
    }

    // Projection to Summary Response
    private StockSummaryResponse toSummaryResponse(
            StockSummaryProjection projection) {

        return new StockSummaryResponse(
                projection.getProductSku(),
                projection.getCurrentQuantity(),
                projection.getTotalStockIn(),
                projection.getTotalStockOut());
    }

    private InventoryResponse toResponse(Inventory inventory) {
        return new InventoryResponse(
                inventory.getId(),
                inventory.getProductSku(),
                inventory.getQuantity(),
                inventory.getCreatedAt(),
                inventory.getUpdatedAt());
    }
}