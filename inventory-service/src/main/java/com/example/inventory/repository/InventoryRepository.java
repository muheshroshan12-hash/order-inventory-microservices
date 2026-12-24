package com.example.inventory.repository;

import java.time.Instant;

import com.example.inventory.entity.InventoryStock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

public interface InventoryRepository extends JpaRepository<InventoryStock, Long> {

    @Modifying
    @Transactional
    @Query("""
            UPDATE InventoryStock stock
            SET stock.availableQuantity = stock.availableQuantity - :quantity,
                stock.updatedAt = :updatedAt
            WHERE stock.productId = :productId
              AND stock.availableQuantity >= :quantity
            """)
    int reserveIfAvailable(
            @Param("productId") long productId,
            @Param("quantity") int quantity,
            @Param("updatedAt") Instant updatedAt);
}
