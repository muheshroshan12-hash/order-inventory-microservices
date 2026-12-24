package com.example.inventory.messaging;

import com.example.inventory.messaging.event.OrderCreatedEvent;
import com.example.inventory.service.InventoryReservationService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class InventoryKafkaListener {

    private final InventoryReservationService reservations;
    private final InventoryEventPublisher events;

    public InventoryKafkaListener(InventoryReservationService reservations, InventoryEventPublisher events) {
        this.reservations = reservations;
        this.events = events;
    }

    @KafkaListener(topics = "${app.kafka.topics.order-created}")
    public void onOrderCreated(OrderCreatedEvent event) {
        events.publish(reservations.reserve(event));
    }
}
