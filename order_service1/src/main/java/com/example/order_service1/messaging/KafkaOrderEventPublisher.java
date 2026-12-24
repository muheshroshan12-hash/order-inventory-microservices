package com.example.order_service1.messaging;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import com.example.order_service1.exception.KafkaPublishException;
import com.example.order_service1.messaging.event.OrderCreatedEvent;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class KafkaOrderEventPublisher implements OrderEventPublisher {

    private final KafkaTemplate<Object, Object> kafka;
    private final String topic;

    public KafkaOrderEventPublisher(
            KafkaTemplate<Object, Object> kafka,
            @Value("${app.kafka.topics.order-created}") String topic) {
        this.kafka = kafka;
        this.topic = topic;
    }

    @Override
    public void publish(OrderCreatedEvent event) {
        try {
            kafka.send(topic, Long.toString(event.orderId()), event).get(10, TimeUnit.SECONDS);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new KafkaPublishException(event.orderId(), exception);
        } catch (ExecutionException | TimeoutException | org.apache.kafka.common.KafkaException exception) {
            throw new KafkaPublishException(event.orderId(), exception);
        }
    }
}
