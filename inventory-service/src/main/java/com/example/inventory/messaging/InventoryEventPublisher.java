package com.example.inventory.messaging;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import com.example.inventory.messaging.event.InventoryReservationResultEvent;
import org.apache.kafka.common.KafkaException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class InventoryEventPublisher {

    private final KafkaTemplate<Object, Object> kafka;
    private final String topic;

    public InventoryEventPublisher(
            KafkaTemplate<Object, Object> kafka,
            @Value("${app.kafka.topics.inventory-result}") String topic) {
        this.kafka = kafka;
        this.topic = topic;
    }

    public void publish(InventoryReservationResultEvent event) {
        try {
            kafka.send(topic, Long.toString(event.orderId()), event).get(10, TimeUnit.SECONDS);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new KafkaException("Interrupted while publishing inventory result", exception);
        } catch (ExecutionException | TimeoutException exception) {
            throw new KafkaException("Could not publish inventory result", exception);
        }
    }
}
