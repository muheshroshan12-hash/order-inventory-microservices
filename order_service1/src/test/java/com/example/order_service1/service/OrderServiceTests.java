package com.example.order_service1.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import com.example.order_service1.entity.OrderEntity;
import com.example.order_service1.entity.OrderStatus;
import com.example.order_service1.messaging.OrderEventPublisher;
import com.example.order_service1.messaging.event.InventoryReservationResultEvent;
import com.example.order_service1.messaging.event.OrderCreatedEvent;
import com.example.order_service1.repository.OrderRepository;
import org.junit.jupiter.api.Test;

class OrderServiceTests {

    private final OrderRepository orders = mock(OrderRepository.class);
    private final OrderEventPublisher events = mock(OrderEventPublisher.class);
    private final OrderService service = new OrderService(orders, events);

    @Test
    void savesNewOrderAsPendingAndPublishesEvent() {
        saveOrderWithId(1L);

        var order = service.create(1001, 2);

        assertEquals(OrderStatus.PENDING, order.getStatus());
        verify(events).publish(new OrderCreatedEvent(1, 1001, 2));
    }

    @Test
    void confirmsOrderWhenInventoryResultArrives() {
        var order = new OrderEntity(1001, 2, OrderStatus.PENDING);
        when(orders.findById(1L)).thenReturn(Optional.of(order));

        service.applyReservationResult(new InventoryReservationResultEvent(1, true));

        assertEquals(OrderStatus.CONFIRMED, order.getStatus());
        verify(orders).save(order);
    }

    @Test
    void rejectsOrderWhenInventoryResultReportsInsufficientStock() {
        var order = new OrderEntity(1001, 20, OrderStatus.PENDING);
        when(orders.findById(1L)).thenReturn(Optional.of(order));

        service.applyReservationResult(new InventoryReservationResultEvent(1, false));

        assertEquals(OrderStatus.REJECTED, order.getStatus());
    }

    @Test
    void doesNotSaveDuplicateResultForAlreadyUpdatedOrder() {
        var order = new OrderEntity(1001, 2, OrderStatus.CONFIRMED);
        when(orders.findById(1L)).thenReturn(Optional.of(order));

        service.applyReservationResult(new InventoryReservationResultEvent(1, true));

        verify(orders, never()).save(any(OrderEntity.class));
    }

    @Test
    void rejectsResultForUnknownOrder() {
        when(orders.findById(404L)).thenReturn(Optional.empty());

        assertThrows(IllegalStateException.class,
                () -> service.applyReservationResult(new InventoryReservationResultEvent(404, true)));
    }

    private void saveOrderWithId(long id) {
        when(orders.save(any(OrderEntity.class))).thenAnswer(invocation -> {
            var order = (OrderEntity) invocation.getArgument(0);
            order.setId(id);
            return order;
        });
    }
}
