package com.example.order_service1.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.example.order_service1.dto.CreateOrderRequest;
import com.example.order_service1.dto.OrderResponse;
import com.example.order_service1.entity.OrderEntity;
import com.example.order_service1.entity.OrderStatus;
import com.example.order_service1.service.OrderService;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

class OrderControllerTests {

    private final OrderService orders = mock(OrderService.class);
    private final OrderController controller = new OrderController(orders);

    @Test
    void createsOrderAndCanRetrieveIt() {
        var order = new OrderEntity(1001, 2, OrderStatus.CONFIRMED);
        order.setId(1L);
        when(orders.create(1001, 2)).thenReturn(order);
        var response = controller.create(new CreateOrderRequest(1001, 2));

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(OrderStatus.CONFIRMED, response.getBody().status());
        when(orders.findById(1L)).thenReturn(java.util.Optional.of(order));
        assertEquals(OrderResponse.from(order), controller.getById(1).getBody());
    }

    @Test
    void rejectsOrderWithInvalidQuantity() {
        var response = controller.create(new CreateOrderRequest(1001, 0));

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }
}
