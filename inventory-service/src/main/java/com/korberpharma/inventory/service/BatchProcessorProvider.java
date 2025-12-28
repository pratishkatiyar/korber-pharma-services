package com.korberpharma.inventory.service;

import com.korberpharma.inventory.repository.InventoryBatchRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * Provides the appropriate batch processor based on allocation method.
 * Supports different inventory allocation approaches for business requirements.
 */
@Component
public class BatchProcessorProvider {
    
    @Autowired
    private InventoryBatchRepository repository;
    
    /**
     * Gets the appropriate batch processor for the specified allocation method.
     * @param allocationMethod The method to use for batch allocation
     * @return BatchProcessor implementation for the specified method
     */
    public BatchProcessor getProcessor(String allocationMethod) {
        switch (allocationMethod.toLowerCase()) {
            case "expiry":
            case "fifo":
            case "default":
                return new ExpiryBasedProcessor(repository);
            
            default:
                return new ExpiryBasedProcessor(repository);
        }
    }
}