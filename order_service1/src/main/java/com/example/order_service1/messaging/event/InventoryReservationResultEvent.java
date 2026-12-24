package com.example.order_service1.messaging.event;

public record InventoryReservationResultEvent(long orderId, boolean reserved) {
}
