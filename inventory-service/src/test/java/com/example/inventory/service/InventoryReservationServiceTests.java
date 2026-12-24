package com.example.inventory.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.time.Instant;

import com.example.inventory.entity.InventoryReservation;
import com.example.inventory.repository.InventoryRepository;
import com.example.inventory.repository.InventoryReservationRepository;
import com.example.inventory.messaging.event.InventoryReservationResultEvent;
import com.example.inventory.messaging.event.OrderCreatedEvent;
import com.example.inventory.service.InventoryReservationService;
import org.junit.jupiter.api.Test;

class InventoryReservationServiceTests {

    private final InventoryRepository inventory = mock(InventoryRepository.class);
    private final InventoryReservationRepository reservations = mock(InventoryReservationRepository.class);
    private final InventoryReservationService service =
            new InventoryReservationService(inventory, reservations);

    @Test
    void reservesStockAndRecordsOrderForDuplicateProtection() {
        when(reservations.findById(7L)).thenReturn(Optional.empty());
        when(inventory.reserveIfAvailable(eq(1001L), eq(2), any(Instant.class))).thenReturn(1);

        var result = service.reserve(new OrderCreatedEvent(7, 1001, 2));

        assertEquals(new InventoryReservationResultEvent(7, true), result);
        verify(reservations).save(any(InventoryReservation.class));
    }

    @Test
    void returnsPreviousResultWithoutReservingTwice() {
        when(reservations.findById(7L))
                .thenReturn(Optional.of(new InventoryReservation(7, 1001, 2, true)));

        var result = service.reserve(new OrderCreatedEvent(7, 1001, 2));

        assertEquals(new InventoryReservationResultEvent(7, true), result);
        verify(inventory, never()).reserveIfAvailable(
                eq(1001L),
                eq(2),
                any(Instant.class));
        verify(reservations, never()).save(any(InventoryReservation.class));
    }
}
