package com.example.inventory.entity;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "inventory_reservations")
public class InventoryReservation {

    @Id
    @Column(name = "order_id")
    private Long orderId;

    @Column(name = "product_id", nullable = false)
    private long productId;

    @Column(name = "requested_quantity", nullable = false)
    private int requestedQuantity;

    @Column(nullable = false)
    private boolean reserved;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected InventoryReservation() {
    }

    public InventoryReservation(long orderId, long productId, int requestedQuantity, boolean reserved) {
        this.orderId = orderId;
        this.productId = productId;
        this.requestedQuantity = requestedQuantity;
        this.reserved = reserved;
    }

    @PrePersist
    void setCreatedAt() {
        createdAt = Instant.now();
    }

    public long getOrderId() {
        return orderId;
    }

    public long getProductId() {
        return productId;
    }

    public int getRequestedQuantity() {
        return requestedQuantity;
    }

    public boolean isReserved() {
        return reserved;
    }
}
