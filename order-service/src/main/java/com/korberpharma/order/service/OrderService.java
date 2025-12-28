package com.korberpharma.order.service;

import com.korberpharma.order.client.InventoryServiceClient;
import com.korberpharma.order.dto.InventoryResponse;
import com.korberpharma.order.dto.OrderRequest;
import com.korberpharma.order.dto.OrderResponse;
import com.korberpharma.order.entity.Order;
import com.korberpharma.order.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Service layer for order processing operations.
 * Handles order placement, inventory validation, and inventory reservation.
 */
@Service
public class OrderService {
    
    @Autowired
    private OrderRepository orderRepository;
    
    @Autowired
    private InventoryServiceClient inventoryServiceClient;
    
    /**
     * Places a new order after validating inventory availability.
     * Uses FIFO strategy to reserve inventory from batches with earliest expiry dates.
     * 
     * @param orderRequest The order request containing product ID and quantity
     * @return OrderResponse containing order details and status (PLACED or FAILED)
     */
    @Transactional
    public OrderResponse placeOrder(OrderRequest orderRequest) {
        // Step 1: Check if product exists and get available inventory
        InventoryResponse inventory = inventoryServiceClient.getProductInventory(orderRequest.getProductId());
        
        if (inventory == null) {
            return createFailedOrderResponse(orderRequest, "Product not found");
        }
        
        // Step 2: Calculate total available quantity across all batches
        int totalAvailableQuantity = inventory.getBatches().stream()
                .mapToInt(InventoryResponse.BatchInfo::getQuantity)
                .sum();
        
        if (totalAvailableQuantity < orderRequest.getQuantity()) {
            return createFailedOrderResponse(orderRequest, inventory.getProductName(),
                    "Insufficient inventory. Available: " + totalAvailableQuantity);
        }
        
        // Step 3: Determine which batches will be used (FIFO - earliest expiry first)
        List<Long> batchIdsToUse = determineBatchesToUse(inventory.getBatches(), orderRequest.getQuantity());
        
        // Step 4: Reserve inventory from the determined batches
        boolean inventoryReserved = inventoryServiceClient.reserveInventory(
                orderRequest.getProductId(), orderRequest.getQuantity(), batchIdsToUse);
        
        if (!inventoryReserved) {
            return createFailedOrderResponse(orderRequest, inventory.getProductName(),
                    "Failed to reserve inventory - concurrent modification detected");
        }
        
        // Step 5: Create and save the order
        Order order = createNewOrder(orderRequest, inventory.getProductName());
        Order savedOrder = orderRepository.save(order);
        
        // Step 6: Return success response
        return new OrderResponse(
                savedOrder.getOrderId(),
                savedOrder.getProductId(),
                savedOrder.getProductName(),
                savedOrder.getQuantity(),
                savedOrder.getStatus().toString(),
                batchIdsToUse,
                "Order placed successfully. Inventory reserved from " + batchIdsToUse.size() + " batch(es)."
        );
    }
    
    /**
     * Determines which batches to use for inventory reservation based on FIFO strategy.
     */
    private List<Long> determineBatchesToUse(List<InventoryResponse.BatchInfo> batches, Integer quantityNeeded) {
        List<Long> batchIds = new ArrayList<>();
        int remainingQuantity = quantityNeeded;
        
        for (InventoryResponse.BatchInfo batch : batches) {
            if (remainingQuantity <= 0) break;
            
            if (batch.getQuantity() > 0) {
                batchIds.add(batch.getBatchId());
                remainingQuantity -= Math.min(batch.getQuantity(), remainingQuantity);
            }
        }
        
        return batchIds;
    }
    
    /**
     * Creates a new Order entity from the request.
     */
    private Order createNewOrder(OrderRequest request, String productName) {
        Order order = new Order();
        order.setProductId(request.getProductId());
        order.setProductName(productName);
        order.setQuantity(request.getQuantity());
        order.setStatus(Order.OrderStatus.PLACED);
        order.setOrderDate(LocalDate.now());
        return order;
    }
    
    /**
     * Creates a failed order response when product is not found.
     */
    private OrderResponse createFailedOrderResponse(OrderRequest request, String message) {
        return new OrderResponse(null, request.getProductId(), null, request.getQuantity(),
                "FAILED", new ArrayList<>(), message);
    }
    
    /**
     * Creates a failed order response when product exists but order cannot be fulfilled.
     */
    private OrderResponse createFailedOrderResponse(OrderRequest request, String productName, String message) {
        return new OrderResponse(null, request.getProductId(), productName, request.getQuantity(),
                "FAILED", new ArrayList<>(), message);
    }
}