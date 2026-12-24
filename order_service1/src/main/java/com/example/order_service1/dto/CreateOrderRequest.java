package com.example.order_service1.dto;

public record CreateOrderRequest(long productId, int quantity) {
}
