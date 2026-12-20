package com.stockrush.stockrush.service;

import com.stockrush.stockrush.dto.OrderDto;
import com.stockrush.stockrush.dto.PlaceOrderDto;
import com.stockrush.stockrush.entity.Order;
import com.stockrush.stockrush.exception.InsufficientStockException;
import com.stockrush.stockrush.exception.ProductNotFoundException;
import com.stockrush.stockrush.repository.OrderRepository;
import com.stockrush.stockrush.repository.ProductRepository;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;

@Service
public class OrderService {
    OrderRepository orderRepository;
    ProductRepository productRepository;
    StringRedisTemplate stringRedisTemplate;

    public OrderService(OrderRepository orderRepository,
                        ProductRepository productRepository,
                        StringRedisTemplate stringRedisTemplate) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.stringRedisTemplate = stringRedisTemplate;
    }

    @Transactional
    public OrderDto placeOrder(Long userId, PlaceOrderDto dto) {
        Long productId = dto.getProductId();
        int qty = dto.getQuantity();
        String key = "stock:" + productId;

        if (qty <= 0) throw new IllegalArgumentException("Quantity must be greater than 0");

        if (stringRedisTemplate.opsForValue().get(key) == null)
            throw new ProductNotFoundException(productId);

        // Gate: DECRBY is atomic. The returned value is the stock left after our subtraction.
        long remaining = stringRedisTemplate.opsForValue().decrement(key, qty);
        if (remaining < 0) {
            stringRedisTemplate.opsForValue().increment(key, qty);   // give the units back
            throw new InsufficientStockException((int)remaining + qty, qty);   // what was there before us
        }

        // Redis said yes. From here on, any failure must give the units back to Redis.
        try {
            int rows = productRepository.decrementStock(productId, qty);
            if (rows == 0)
                throw new IllegalStateException("Postgres stock mismatch for product " + productId);

            Order order = new Order();
            order.setUserId(userId);
            order.setProductId(productId);
            order.setQuantity(qty);
            order.setCreatedAt(Instant.now());

            return OrderToDto(orderRepository.save(order));
        } catch (RuntimeException e) {
            stringRedisTemplate.opsForValue().increment(key, qty);
            throw e;
        }
    }

    public OrderDto OrderToDto(Order order) {
        OrderDto orderDto = new OrderDto();
        orderDto.setOrderId(order.getOrderId());
        orderDto.setUserId(order.getUserId());
        orderDto.setProductId(order.getProductId());
        orderDto.setQuantity(order.getQuantity());
        orderDto.setCreatedAt(order.getCreatedAt());
        return orderDto;
    }

}
