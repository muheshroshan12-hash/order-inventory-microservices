package com.example.inventory.controller;

import java.time.Instant;

import com.example.inventory.dto.ProductStock;
import com.example.inventory.dto.ReservationResult;
import com.example.inventory.dto.ReserveStockRequest;
import com.example.inventory.dto.SetStockRequest;
import com.example.inventory.entity.InventoryStock;
import com.example.inventory.repository.InventoryRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/inventory")
public class InventoryController {

    private final InventoryRepository inventory;

    public InventoryController(InventoryRepository inventory) {
        this.inventory = inventory;
    }

    @GetMapping("/{productId}")
    public ResponseEntity<ProductStock> getStock(@PathVariable long productId) {
        return inventory.findById(productId)
                .map(stock -> ResponseEntity.ok(new ProductStock(productId, stock.getAvailableQuantity())))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PutMapping("/{productId}")
    public ResponseEntity<ProductStock> setStock(
            @PathVariable long productId,
            @RequestBody SetStockRequest request) {
        if (productId <= 0 || request.quantity() < 0) {
            return ResponseEntity.badRequest().build();
        }

        var stock = inventory.findById(productId)
                .orElseGet(() -> new InventoryStock(productId, request.quantity()));
        stock.setAvailableQuantity(request.quantity());
        var saved = inventory.save(stock);
        return ResponseEntity.ok(new ProductStock(productId, saved.getAvailableQuantity()));
    }

    @PostMapping("/{productId}/reserve")
    public ResponseEntity<ReservationResult> reserve(
            @PathVariable long productId,
            @RequestBody ReserveStockRequest request) {
        if (productId <= 0 || request.quantity() <= 0) {
            return ResponseEntity.badRequest().build();
        }

        int rowsUpdated = inventory.reserveIfAvailable(productId, request.quantity(), Instant.now());
        var stock = inventory.findById(productId);
        if (stock.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        var reservation = new ReservationResult(
                productId, request.quantity(), stock.get().getAvailableQuantity(), rowsUpdated == 1);
        if (rowsUpdated == 0) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(reservation);
        }
        return ResponseEntity.ok(reservation);
    }

}
