package com.stockrush.stockrush.controller;

import com.stockrush.stockrush.dto.OrderDto;
import com.stockrush.stockrush.dto.PlaceOrderDto;
import com.stockrush.stockrush.service.OrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    OrderService orderService;

    OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public ResponseEntity<OrderDto> placeOrder(@RequestHeader(value = "X-User-Id", required = true) Long userId,
                                               @RequestHeader(value = "Idempotency-Key", required = true) String idempotencyKey,
                                               @RequestBody PlaceOrderDto placeOrderDto) {
        return ResponseEntity.ok(orderService.placeOrder(userId , idempotencyKey, placeOrderDto));
    }


}
