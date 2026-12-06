package com.stockrush.stockrush.service;

import com.stockrush.stockrush.dto.OrderDto;
import com.stockrush.stockrush.dto.PlaceOrderDto;
import com.stockrush.stockrush.entity.Order;
import com.stockrush.stockrush.entity.Product;
import com.stockrush.stockrush.exception.InsufficientStockException;
import com.stockrush.stockrush.exception.ProductNotFoundException;
import com.stockrush.stockrush.repository.OrderRepository;
import com.stockrush.stockrush.repository.ProductRepository;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;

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

    public OrderDto placeOrder(Long userId, PlaceOrderDto placeOrderDto) {
        String stockString = stringRedisTemplate.opsForValue().get("stock:" + placeOrderDto.getProductId());
        if (stockString == null)throw new ProductNotFoundException(placeOrderDto.getProductId());

        int stockQuantity = Integer.parseInt(stockString);

        Product product = productRepository.findById(placeOrderDto.getProductId()).orElseThrow(
                () -> new ProductNotFoundException(placeOrderDto.getProductId()));

                    if (stockQuantity - placeOrderDto.getQuantity() >= 0) {
                        product.setStock(product.getStock() - placeOrderDto.getQuantity());

                        productRepository.save(product);
                        stringRedisTemplate.opsForValue()
                                .set("stock:" + product.getProductId(),
                         String.valueOf(stockQuantity - placeOrderDto.getQuantity()));
                    }
                    else throw new InsufficientStockException(stockQuantity, placeOrderDto.getQuantity());

        Order order = new Order();
        order.setUserId(userId);
        order.setProductId(placeOrderDto.getProductId());
        order.setQuantity(placeOrderDto.getQuantity());
        order.setCreatedAt(Instant.now());

        Order savedOrder = orderRepository.save(order);

        return OrderToDto(savedOrder);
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
