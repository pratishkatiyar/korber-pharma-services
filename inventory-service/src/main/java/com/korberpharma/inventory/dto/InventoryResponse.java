package com.korberpharma.inventory.dto;

import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

/**
 * Response DTO for inventory queries.
 * Contains product information and all available batches sorted by expiry date (FIFO).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class InventoryResponse {
    private Long productId;
    private String productName;
    private List<BatchInfo> batches;
    
    /**
     * Information about a specific inventory batch.
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BatchInfo {
        private Long batchId;
        private Integer quantity;
        private LocalDate expiryDate;
    }
}