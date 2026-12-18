
package com.stockwise.product.service;

import com.stockwise.product.dto.ProductRequest;
import com.stockwise.product.dto.ProductResponse;
import com.stockwise.product.entity.Product;
import com.stockwise.product.repository.ProductRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    // Create Product
    public ProductResponse createProduct(ProductRequest request) {

        if (productRepository.existsBySku(request.getSku())) {
            throw new IllegalStateException(
                "Cannot create product: SKU '"
                + request.getSku() + "' is already registered."
            );
        }

        Product product = new Product();

        product.setName(request.getName());
        product.setSku(request.getSku());
        product.setPrice(request.getPrice());
        product.setUnit(request.getUnit());

        Product savedProduct = productRepository.save(product);

        return toResponse(savedProduct);
    }

    // Get All Products
    @Transactional(readOnly = true)
    public List<ProductResponse> getAllProducts() {

        return productRepository.findAll()
            .stream()
            .map(this::toResponse)
            .toList();
    }

    // Get Product By SKU
    @Transactional(readOnly = true)
    public ProductResponse getProductBySku(String sku) {

        Product product = productRepository.findBySku(sku)
            .orElseThrow(() -> new IllegalArgumentException(
                "Cannot retrieve product: product with SKU "
                + sku + " was not found."
            ));

        return toResponse(product);
    }

    // Update Product By SKU
    public ProductResponse updateProduct(
            String sku,
            ProductRequest request) {

        Product product = productRepository.findBySku(sku)
            .orElseThrow(() -> new IllegalArgumentException(
                "Cannot update product: product with SKU "
                + sku + " was not found."
            ));

        // Check whether the new SKU is already registered
        if (!product.getSku().equals(request.getSku())
                && productRepository.existsBySku(request.getSku())) {

            throw new IllegalStateException(
                "Cannot update product: SKU '"
                + request.getSku() + "' is already registered."
            );
        }

        product.setName(request.getName());
        product.setSku(request.getSku());
        product.setPrice(request.getPrice());
        product.setUnit(request.getUnit());

        Product updatedProduct = productRepository.save(product);

        return toResponse(updatedProduct);
    }

    // Delete Product By SKU
    public ProductResponse deleteProduct(String sku) {

        Product product = productRepository.findBySku(sku)
            .orElseThrow(() -> new IllegalArgumentException(
                "Cannot delete product: product with SKU "
                + sku + " was not found."
            ));

        ProductResponse response = toResponse(product);

        productRepository.delete(product);

        return response;
    }

    // Entity to Response DTO
    private ProductResponse toResponse(Product product) {

        return new ProductResponse(
            product.getId(),
            product.getName(),
            product.getSku(),
            product.getPrice(),
            product.getUnit(),
            product.getCreatedAt(),
            product.getUpdatedAt()
        );
    }
}
