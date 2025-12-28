package com.korberpharma.order.client;

import com.korberpharma.order.dto.InventoryResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.Map;

/**
 * Client for communicating with the Inventory Service.
 * Handles all HTTP communication for inventory-related operations.
 */
@Component
public class InventoryServiceClient {
    
    private final WebClient webClient;
    
    public InventoryServiceClient(@Value("${inventory.service.url:http://localhost:8081}") String inventoryServiceUrl) {
        this.webClient = WebClient.builder()
                .baseUrl(inventoryServiceUrl)
                .build();
    }
    
    /**
     * Retrieves inventory information for a specific product.
     * 
     * @param productId The ID of the product to get inventory for
     * @return InventoryResponse containing product and batch information, null if product not found
     */
    public InventoryResponse getProductInventory(Long productId) {
        return webClient.get()
                .uri("/inventory/{productId}", productId)
                .retrieve()
                .bodyToMono(InventoryResponse.class)
                .block();
    }
    
    /**
     * Reserves inventory for an order by updating batch quantities.
     * 
     * @param productId The product ID to reserve inventory for
     * @param quantity The quantity to reserve
     * @param batchIds The batch IDs that were used for tracking
     * @return true if inventory was successfully reserved, false otherwise
     */
    public boolean reserveInventory(Long productId, Integer quantity, List<Long> batchIds) {
        Map<String, Object> request = Map.of(
            "productId", productId,
            "quantity", quantity,
            "batchIds", batchIds
        );
        
        Map<String, Object> response = webClient.post()
                .uri("/inventory/update")
                .bodyValue(request)
                .retrieve()
                .bodyToMono(Map.class)
                .block();
        
        return response != null && Boolean.TRUE.equals(response.get("success"));
    }
}