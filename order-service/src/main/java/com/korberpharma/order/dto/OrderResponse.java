package com.korberpharma.order.dto;

import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Response DTO for order placement operations.
 * Contains the result of an order placement attempt, including success/failure information.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderResponse {
    
    /** The generated order ID (null if order failed) */
    private Long orderId;
    
    /** The product ID that was ordered */
    private Long productId;
    
    /** The name of the product that was ordered */
    private String productName;
    
    /** The quantity that was ordered */
    private Integer quantity;
    
    /** The status of the order (PLACED, FAILED, etc.) */
    private String status;
    
    /** List of batch IDs from which inventory was reserved */
    private List<Long> reservedFromBatchIds;
    
    /** Human-readable message about the order result */
    private String message;
}