package com.example.inventory.messaging.event;

public record InventoryReservationResultEvent(long orderId, boolean reserved) {
}
