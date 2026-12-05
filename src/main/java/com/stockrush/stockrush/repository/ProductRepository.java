package com.stockrush.stockrush.repository;

import com.stockrush.stockrush.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Long> {
}
