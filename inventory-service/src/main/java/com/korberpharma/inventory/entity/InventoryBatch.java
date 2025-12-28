package com.korberpharma.inventory.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDate;

/**
 * Entity representing an inventory batch with expiry date tracking.
 * Each batch contains a specific quantity of a product with an expiry date.
 * Used for FIFO (First In, First Out) inventory management.
 */
@Entity
@Table(name = "inventory_batches")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class InventoryBatch {
    
    @Id
    @Column(name = "batch_id")
    private Long batchId;
    
    @Column(name = "product_id", nullable = false)
    private Long productId;
    
    @Column(name = "product_name", nullable = false)
    private String productName;
    
    @Column(name = "quantity", nullable = false)
    private Integer quantity;
    
    @Column(name = "expiry_date", nullable = false)
    private LocalDate expiryDate;
}