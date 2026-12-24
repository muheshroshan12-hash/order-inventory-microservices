package com.example.inventory.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import java.time.Instant;

import com.example.inventory.dto.ReserveStockRequest;
import com.example.inventory.entity.InventoryStock;
import com.example.inventory.repository.InventoryRepository;
import com.example.inventory.controller.InventoryController;
class InventoryControllerTests {

    private final InventoryRepository inventory = mock(InventoryRepository.class);
    private final InventoryController controller = new InventoryController(inventory);

    @Test
    void reservesStockWhenAvailable() {
        when(inventory.reserveIfAvailable(eq(1001L), eq(3), any(Instant.class))).thenReturn(1);
        when(inventory.findById(1001L)).thenReturn(
                java.util.Optional.of(new InventoryStock(1001, 7)));
        var response = controller.reserve(1001, new ReserveStockRequest(3));

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(7, response.getBody().quantityRemaining());
    }

    @Test
    void rejectsReservationWhenStockIsInsufficient() {
        when(inventory.reserveIfAvailable(eq(1002L), eq(6), any(Instant.class))).thenReturn(0);
        when(inventory.findById(1002L)).thenReturn(
                java.util.Optional.of(new InventoryStock(1002, 5)));
        var response = controller.reserve(1002, new ReserveStockRequest(6));

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertEquals(5, response.getBody().quantityRemaining());
    }
}
