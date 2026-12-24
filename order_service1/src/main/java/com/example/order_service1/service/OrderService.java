package com.example.order_service1.service;

import java.util.Optional;

import com.example.order_service1.entity.OrderEntity;
import com.example.order_service1.entity.OrderStatus;
import com.example.order_service1.messaging.OrderEventPublisher;
import com.example.order_service1.messaging.event.InventoryReservationResultEvent;
import com.example.order_service1.messaging.event.OrderCreatedEvent;
import com.example.order_service1.repository.OrderRepository;
import org.springframework.stereotype.Service;

@Service
public class OrderService {

    private final OrderRepository orders;
    private final OrderEventPublisher events;

    public OrderService(OrderRepository orders, OrderEventPublisher events) {
        this.orders = orders;
        this.events = events;
    }

    public OrderEntity create(long productId, int quantity) {
        var order = orders.save(new OrderEntity(productId, quantity, OrderStatus.PENDING));
        events.publish(new OrderCreatedEvent(order.getId(), productId, quantity));
        return order;
    }

    public Optional<OrderEntity> findById(long id) {
        return orders.findById(id);
    }

    public void applyReservationResult(InventoryReservationResultEvent event) {
        var order = orders.findById(event.orderId())
                .orElseThrow(() -> new IllegalStateException("Reservation result references an unknown order"));
        var newStatus = event.reserved()
                ? OrderStatus.CONFIRMED
                : OrderStatus.REJECTED;
        if (order.getStatus() == newStatus) {
            return;
        }
        if (order.getStatus() != OrderStatus.PENDING) {
            throw new IllegalStateException("Order already has a different final status");
        }
        order.setStatus(newStatus);
        orders.save(order);
    }
}
