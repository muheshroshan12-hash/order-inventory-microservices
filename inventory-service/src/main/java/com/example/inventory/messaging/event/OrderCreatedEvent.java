package com.example.inventory.messaging.event;

public record OrderCreatedEvent(long orderId, long productId, int quantity) {
}
