
package com.stockwise.product.controller;

import com.stockwise.product.dto.ApiResponse;
import com.stockwise.product.dto.ProductRequest;
import com.stockwise.product.dto.ProductResponse;
import com.stockwise.product.service.ProductService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<ProductResponse> createProduct(
            @Valid @RequestBody ProductRequest request) {

        ProductResponse product = productService.createProduct(request);

        return ApiResponse.success(
                "Product created successfully",
                product);
    }

    @GetMapping
    public ApiResponse<List<ProductResponse>> getAllProducts() {

        return ApiResponse.success(
                "Products retrieved successfully",
                productService.getAllProducts());
    }

    @GetMapping("/{id}")
    public ApiResponse<ProductResponse> getProductById(
            @PathVariable Long id) {

        return ApiResponse.success(
                "Product retrieved successfully",
                productService.getProductById(id));
    }

    @PutMapping("/{id}")
    public ApiResponse<ProductResponse> updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody ProductRequest request) {

        ProductResponse product = productService.updateProduct(id, request);

        return ApiResponse.success(
                "Product updated successfully",
                product);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<ProductResponse> deleteProduct(@PathVariable Long id) {
        ProductResponse product = productService.deleteProduct(id);

        return ApiResponse.success(
                "Product deleted successfully",
                product);
    }
}