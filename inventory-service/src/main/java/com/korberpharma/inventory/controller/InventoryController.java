package com.korberpharma.inventory.controller;

import com.korberpharma.inventory.dto.InventoryResponse;
import com.korberpharma.inventory.service.InventoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * REST controller for inventory management operations.
 * Provides endpoints for querying and updating product inventory.
 */
@RestController
@RequestMapping("/inventory")
@Tag(name = "Inventory Management", description = "APIs for managing product inventory with batch tracking")
public class InventoryController {
    
    @Autowired
    private InventoryService inventoryService;
    
    /**
     * Get inventory batches for a specific product.
     * Returns batches sorted by expiry date (FIFO - earliest expiry first).
     */
    @GetMapping("/{productId}")
    @Operation(summary = "Get product inventory", 
               description = "Returns inventory batches for a product, sorted by expiry date (FIFO)")
    public ResponseEntity<InventoryResponse> getProductInventory(@PathVariable Long productId) {
        InventoryResponse response = inventoryService.getProductInventory(productId);
        
        if (response == null) {
            return ResponseEntity.notFound().build();
        }
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Update inventory quantities after an order is placed.
     * Reduces inventory from batches using FIFO strategy.
     */
    @PostMapping("/update")
    @Operation(summary = "Reserve inventory", 
               description = "Reserves inventory quantities for an order using FIFO allocation")
    public ResponseEntity<Map<String, Object>> reserveInventory(@RequestBody Map<String, Object> request) {
        Long productId = Long.valueOf(request.get("productId").toString());
        Integer quantity = Integer.valueOf(request.get("quantity").toString());
        List<Long> batchIds = (List<Long>) request.get("batchIds");
        
        boolean success = inventoryService.reserveInventory(productId, quantity, batchIds);
        
        Map<String, Object> response = Map.of(
            "success", success,
            "message", success ? "Inventory reserved successfully" : "Failed to reserve inventory - insufficient stock"
        );
        
        return ResponseEntity.ok(response);
    }
}