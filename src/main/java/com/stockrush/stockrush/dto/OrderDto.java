package com.stockrush.stockrush.dto;

import lombok.Data;

import java.time.Instant;

@Data
public class OrderDto {

    private Long orderId;
    private Long userId;
    private Long productId;
    private int quantity;

    private Instant createdAt;
    private String idempotencyKey;
}

