package com.korberpharma.order.dto;

import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

/**
 * Request DTO for placing a new order.
 * Contains the essential information needed to create an order.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderRequest {
    
    /** The ID of the product to order */
    private Long productId;
    
    /** The quantity of the product to order */
    private Integer quantity;
}