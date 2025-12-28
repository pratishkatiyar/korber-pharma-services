package com.korberpharma.inventory.service;

import com.korberpharma.inventory.entity.InventoryBatch;
import java.util.List;

/**
 * Interface for processing inventory batches using different allocation methods.
 * Supports various batch processing approaches like expiry-based, priority-based, etc.
 */
public interface BatchProcessor {
    
    /**
     * Retrieves inventory batches for a product, sorted according to the allocation method.
     * @param productId The product ID to get inventory for
     * @return List of inventory batches sorted by allocation method
     */
    List<InventoryBatch> getAvailableBatches(Long productId);
    
    /**
     * Allocates inventory by reducing quantities from batches.
     * @param productId The product ID to allocate from
     * @param quantityNeeded The quantity to allocate
     * @param batchIds The batch IDs that were used for tracking
     * @return true if inventory was successfully allocated, false if insufficient stock
     */
    boolean allocateFromBatches(Long productId, Integer quantityNeeded, List<Long> batchIds);
}