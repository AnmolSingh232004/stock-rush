package com.stockrush.stockrush.repository;

import com.stockrush.stockrush.entity.Order;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Map;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {

    /** Number of orders placed for the given product. */
    Long countByProductId(Long productId);

    @Transactional
    void deleteAllByProductId(long l);

    Optional<Order> getOrderByProductId(Long productId);

}
