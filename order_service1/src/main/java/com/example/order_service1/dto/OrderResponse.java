package com.example.order_service1.dto;

import java.time.Instant;

import com.example.order_service1.entity.OrderEntity;
import com.example.order_service1.entity.OrderStatus;

public record OrderResponse(
        long id,
        long productId,
        int quantity,
        OrderStatus status,
        Instant createdAt) {

    public static OrderResponse from(OrderEntity order) {
        return new OrderResponse(
                order.getId(),
                order.getProductId(),
                order.getQuantity(),
                order.getStatus(),
                order.getCreatedAt());
    }
}
