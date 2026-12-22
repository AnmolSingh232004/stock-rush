package com.stockrush.stockrush.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.Instant;

@Entity
@Data
@Table(name = "orders", uniqueConstraints =
        @UniqueConstraint(columnNames = {"user_id", "idempotency_key"}))
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long orderId;
    private Long userId;
    private Long productId;
    private int quantity;

    private Instant createdAt;
    private String idempotencyKey;
}
