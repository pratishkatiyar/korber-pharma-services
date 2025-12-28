package com.korberpharma.inventory.service;

import com.korberpharma.inventory.dto.InventoryResponse;
import com.korberpharma.inventory.entity.InventoryBatch;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service layer for inventory management operations.
 * Handles business logic for inventory queries and updates using configurable batch processing methods.
 */
@Service
public class InventoryService {
    
    @Autowired
    private BatchProcessorProvider processorProvider;
    
    /**
     * Retrieves inventory information for a specific product.
     * Returns batches sorted by expiry date (expiry-based allocation).
     * 
     * @param productId The ID of the product to get inventory for
     * @return InventoryResponse containing product info and available batches, null if product not found
     */
    public InventoryResponse getProductInventory(Long productId) {
        BatchProcessor processor = processorProvider.getProcessor("expiry");
        List<InventoryBatch> batches = processor.getAvailableBatches(productId);
        
        if (batches.isEmpty()) {
            return null; // Product not found
        }
        
        String productName = batches.get(0).getProductName();
        List<InventoryResponse.BatchInfo> batchInfos = batches.stream()
                .map(batch -> new InventoryResponse.BatchInfo(
                        batch.getBatchId(),
                        batch.getQuantity(),
                        batch.getExpiryDate()))
                .collect(Collectors.toList());
        
        return new InventoryResponse(productId, productName, batchInfos);
    }
    
    /**
     * Reserves inventory for an order by reducing quantities from available batches.
     * Uses expiry-based allocation (earliest expiry dates first).
     * 
     * @param productId The product ID to reserve inventory for
     * @param quantityToReserve The quantity to reserve
     * @param batchIds The batch IDs that were used (for tracking purposes)
     * @return true if inventory was successfully reserved, false if insufficient stock
     */
    public boolean reserveInventory(Long productId, Integer quantityToReserve, List<Long> batchIds) {
        BatchProcessor processor = processorProvider.getProcessor("expiry");
        return processor.allocateFromBatches(productId, quantityToReserve, batchIds);
    }
}