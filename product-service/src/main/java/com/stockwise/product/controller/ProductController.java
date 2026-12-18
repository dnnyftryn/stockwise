
package com.stockwise.product.controller;

import com.stockwise.product.dto.ApiResponse;
import com.stockwise.product.dto.ProductRequest;
import com.stockwise.product.dto.ProductResponse;
import com.stockwise.product.service.ProductService;

import jakarta.validation.Valid;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@Tag(name = "Products", description = "Endpoints for managing household products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @Operation(summary = "Create a new product", description = "Creates a new product with a unique SKU.", responses = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Product created successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid request data"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "SKU already exists")
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<ProductResponse> createProduct(
            @Valid @RequestBody ProductRequest request) {

        ProductResponse product = productService.createProduct(request);

        return ApiResponse.success(
                "Product created successfully",
                product);
    }

    @Operation(summary = "Get all products", description = "Retrieves all registered products.", responses = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Products retrieved successfully")
    })
    @GetMapping
    public ApiResponse<List<ProductResponse>> getAllProducts() {

        return ApiResponse.success(
                "Products retrieved successfully",
                productService.getAllProducts());
    }

    @GetMapping("/sku/{sku}")
    @Operation(summary = "Get product by SKU", description = "Retrieve product details using its unique SKU")
    public ApiResponse<ProductResponse> getProductBySku(
            @Parameter(description = "Unique product SKU", example = "BRG-001") @PathVariable String sku) {
        return ApiResponse.success(
                "Product retrieved successfully",
                productService.getProductBySku(sku));
    }

    @Operation(summary = "Update product", description = "Updates an existing product by its SKU.", responses = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Product updated successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid request data"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Product not found"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "SKU already exists")
    })
    @PutMapping("/{sku}")
    public ApiResponse<ProductResponse> updateProduct(
            @Parameter(description = "Product ID", example = "1") @PathVariable String sku,
            @Valid @RequestBody ProductRequest request) {

        ProductResponse product = productService.updateProduct(sku, request);

        return ApiResponse.success(
                "Product updated successfully",
                product);
    }

    @Operation(summary = "Delete product", description = "Deletes an existing product by its SKU.", responses = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Product deleted successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Product not found")
    })
    @DeleteMapping("/{sku}")
    public ApiResponse<ProductResponse> deleteProduct(
            @Parameter(description = "Product ID", example = "1") @PathVariable String sku) {

        ProductResponse product = productService.deleteProduct(sku);

        return ApiResponse.success(
                "Product deleted successfully",
                product);
    }
}
