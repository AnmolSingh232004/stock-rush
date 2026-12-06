package com.stockrush.stockrush.repository;

import com.stockrush.stockrush.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, Long> {

    /** Number of orders placed for the given product. */
    Long countByProductId(Long productId);
}
