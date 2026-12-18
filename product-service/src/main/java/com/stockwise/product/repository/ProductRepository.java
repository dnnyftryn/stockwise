package com.stockwise.product.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.stockwise.product.entity.Product;

public interface ProductRepository extends JpaRepository<Product, Long> {
    Optional<Product> findBySku(String sku);

    boolean existsBySku(String sku);
}