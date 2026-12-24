package com.example.inventory.dto;

public record ReservationResult(long productId, int requested, int quantityRemaining, boolean reserved) {
}
