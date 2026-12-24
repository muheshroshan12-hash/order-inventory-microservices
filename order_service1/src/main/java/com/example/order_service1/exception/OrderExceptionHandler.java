package com.example.order_service1.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class OrderExceptionHandler {

    @ExceptionHandler(KafkaPublishException.class)
    public ResponseEntity<KafkaUnavailableResponse> handleKafkaUnavailable(KafkaPublishException exception) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(new KafkaUnavailableResponse(exception.getOrderId(), "PENDING", exception.getMessage()));
    }

    public record KafkaUnavailableResponse(long orderId, String status, String message) {
    }
}
