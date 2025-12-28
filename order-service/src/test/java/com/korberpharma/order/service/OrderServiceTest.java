package com.korberpharma.order.service;

import com.korberpharma.order.client.InventoryServiceClient;
import com.korberpharma.order.dto.InventoryResponse;
import com.korberpharma.order.dto.OrderRequest;
import com.korberpharma.order.dto.OrderResponse;
import com.korberpharma.order.entity.Order;
import com.korberpharma.order.repository.OrderRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for OrderService.
 * Tests order placement logic with mocked dependencies.
 */
@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private InventoryServiceClient inventoryServiceClient;

    @InjectMocks
    private OrderService orderService;

    @Test
    void testPlaceOrder_Success() {
        // Given: Available inventory and valid order request
        OrderRequest request = new OrderRequest(1002L, 3);
        
        InventoryResponse inventoryResponse = new InventoryResponse(1002L, "Smartphone", 
            Arrays.asList(
                new InventoryResponse.BatchInfo(9L, 29, "2026-05-31"),
                new InventoryResponse.BatchInfo(10L, 83, "2026-11-15")
            ));
        
        Order savedOrder = new Order(5012L, 1002L, "Smartphone", 3, Order.OrderStatus.PLACED, null);
        
        when(inventoryServiceClient.getProductInventory(1002L)).thenReturn(inventoryResponse);
        when(inventoryServiceClient.reserveInventory(eq(1002L), eq(3), any())).thenReturn(true);
        when(orderRepository.save(any(Order.class))).thenReturn(savedOrder);

        // When: Placing the order
        OrderResponse response = orderService.placeOrder(request);

        // Then: Order should be placed successfully
        assertNotNull(response);
        assertEquals(5012L, response.getOrderId());
        assertEquals(1002L, response.getProductId());
        assertEquals("Smartphone", response.getProductName());
        assertEquals(3, response.getQuantity());
        assertEquals("PLACED", response.getStatus());
        assertTrue(response.getMessage().contains("Order placed successfully"));
        assertFalse(response.getReservedFromBatchIds().isEmpty());
    }

    @Test
    void testPlaceOrder_ProductNotFound() {
        // Given: Non-existent product
        OrderRequest request = new OrderRequest(9999L, 3);
        when(inventoryServiceClient.getProductInventory(9999L)).thenReturn(null);

        // When: Attempting to place order
        OrderResponse response = orderService.placeOrder(request);

        // Then: Order should fail with appropriate message
        assertNotNull(response);
        assertNull(response.getOrderId());
        assertEquals("FAILED", response.getStatus());
        assertEquals("Product not found", response.getMessage());
    }

    @Test
    void testPlaceOrder_InsufficientInventory() {
        // Given: Insufficient inventory for the requested quantity
        OrderRequest request = new OrderRequest(1002L, 150);
        
        InventoryResponse inventoryResponse = new InventoryResponse(1002L, "Smartphone", 
            Arrays.asList(
                new InventoryResponse.BatchInfo(9L, 29, "2026-05-31"),
                new InventoryResponse.BatchInfo(10L, 83, "2026-11-15")
            ));
        
        when(inventoryServiceClient.getProductInventory(1002L)).thenReturn(inventoryResponse);

        // When: Attempting to place order with insufficient inventory
        OrderResponse response = orderService.placeOrder(request);

        // Then: Order should fail with insufficient inventory message
        assertNotNull(response);
        assertNull(response.getOrderId());
        assertEquals("FAILED", response.getStatus());
        assertTrue(response.getMessage().contains("Insufficient inventory"));
    }
}