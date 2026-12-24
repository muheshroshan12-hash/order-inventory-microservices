package com.example.order_service1.exception;

public class KafkaPublishException extends RuntimeException {

    private final long orderId;

    public KafkaPublishException(long orderId, Throwable cause) {
        super("Could not publish the order event; order remains pending", cause);
        this.orderId = orderId;
    }

    public long getOrderId() {
        return orderId;
    }
}
