package com.example.order_service1.messaging.event;

public record OrderCreatedEvent(long orderId, long productId, int quantity) {
}
