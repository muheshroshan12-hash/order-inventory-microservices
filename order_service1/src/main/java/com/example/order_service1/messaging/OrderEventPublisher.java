package com.example.order_service1.messaging;

import com.example.order_service1.messaging.event.OrderCreatedEvent;

public interface OrderEventPublisher {

    void publish(OrderCreatedEvent event);
}
