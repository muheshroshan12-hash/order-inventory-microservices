package com.example.inventory.service;

import java.time.Instant;

import com.example.inventory.entity.InventoryReservation;
import com.example.inventory.repository.InventoryRepository;
import com.example.inventory.repository.InventoryReservationRepository;
import com.example.inventory.messaging.event.InventoryReservationResultEvent;
import com.example.inventory.messaging.event.OrderCreatedEvent;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InventoryReservationService {

    private final InventoryRepository inventory;
    private final InventoryReservationRepository reservations;

    public InventoryReservationService(
            InventoryRepository inventory,
            InventoryReservationRepository reservations) {
        this.inventory = inventory;
        this.reservations = reservations;
    }

    @Transactional
    public InventoryReservationResultEvent reserve(OrderCreatedEvent event) {
        if (event.orderId() <= 0 || event.productId() <= 0 || event.quantity() <= 0) {
            throw new IllegalArgumentException("Order event contains invalid identifiers or quantity");
        }

        var existing = reservations.findById(event.orderId());
        if (existing.isPresent()) {
            return new InventoryReservationResultEvent(event.orderId(), existing.get().isReserved());
        }

        boolean reserved = inventory.reserveIfAvailable(event.productId(), event.quantity(), Instant.now()) == 1;
        reservations.save(new InventoryReservation(
                event.orderId(), event.productId(), event.quantity(), reserved));
        return new InventoryReservationResultEvent(event.orderId(), reserved);
    }
}
