package com.korberpharma.inventory.service;

import com.korberpharma.inventory.entity.InventoryBatch;
import com.korberpharma.inventory.repository.InventoryBatchRepository;
import java.util.List;

/**
 * Processes inventory batches based on expiry dates.
 * Uses earliest expiry dates first to minimize waste and ensure product freshness.
 */
public class ExpiryBasedProcessor implements BatchProcessor {
    
    private final InventoryBatchRepository repository;
    
    public ExpiryBasedProcessor(InventoryBatchRepository repository) {
        this.repository = repository;
    }
    
    @Override
    public List<InventoryBatch> getAvailableBatches(Long productId) {
        return repository.findByProductIdOrderByExpiryDateAsc(productId);
    }
    
    @Override
    public boolean allocateFromBatches(Long productId, Integer quantityNeeded, List<Long> batchIds) {
        List<InventoryBatch> availableBatches = repository.findAvailableBatchesByProductId(productId);
        int remainingQuantity = quantityNeeded;
        
        // Process batches by expiry date (earliest first)
        for (InventoryBatch batch : availableBatches) {
            if (remainingQuantity <= 0) break;
            
            int quantityToAllocate = Math.min(batch.getQuantity(), remainingQuantity);
            batch.setQuantity(batch.getQuantity() - quantityToAllocate);
            remainingQuantity -= quantityToAllocate;
            repository.save(batch);
        }
        
        return remainingQuantity == 0; // true if all quantity was successfully allocated
    }
}