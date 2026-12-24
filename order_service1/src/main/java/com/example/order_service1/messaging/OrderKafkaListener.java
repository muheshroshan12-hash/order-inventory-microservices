package com.example.order_service1.messaging;

import com.example.order_service1.messaging.event.InventoryReservationResultEvent;
import com.example.order_service1.service.OrderService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class OrderKafkaListener {

    private final OrderService orders;

    public OrderKafkaListener(OrderService orders) {
        this.orders = orders;
    }

    @KafkaListener(topics = "${app.kafka.topics.inventory-result}")
    public void onReservationResult(InventoryReservationResultEvent event) {
        orders.applyReservationResult(event);
    }
}
