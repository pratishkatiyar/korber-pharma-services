package com.korberpharma.inventory.service;

import com.korberpharma.inventory.dto.InventoryResponse;
import com.korberpharma.inventory.entity.InventoryBatch;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for InventoryService.
 * Tests inventory retrieval and allocation logic with mocked dependencies.
 */
@ExtendWith(MockitoExtension.class)
class InventoryServiceTest {

    @Mock
    private BatchProcessorProvider processorProvider;

    @Mock
    private BatchProcessor batchProcessor;

    @InjectMocks
    private InventoryService inventoryService;

    @BeforeEach
    void setUp() {
        when(processorProvider.getProcessor(any())).thenReturn(batchProcessor);
    }

    @Test
    void testGetProductInventory_Success() {
        // Given: Available inventory batches for a product
        Long productId = 1001L;
        List<InventoryBatch> batches = Arrays.asList(
            new InventoryBatch(1L, 1001L, "Laptop", 50, LocalDate.of(2025, 12, 31)),
            new InventoryBatch(2L, 1001L, "Laptop", 30, LocalDate.of(2026, 3, 15))
        );
        
        when(batchProcessor.getAvailableBatches(productId)).thenReturn(batches);

        // When: Getting product inventory
        InventoryResponse response = inventoryService.getProductInventory(productId);

        // Then: Should return inventory with batches sorted by expiry date
        assertNotNull(response);
        assertEquals(productId, response.getProductId());
        assertEquals("Laptop", response.getProductName());
        assertEquals(2, response.getBatches().size());
        assertEquals(50, response.getBatches().get(0).getQuantity());
    }

    @Test
    void testGetProductInventory_ProductNotFound() {
        // Given: No inventory batches found for product
        Long productId = 9999L;
        when(batchProcessor.getAvailableBatches(productId)).thenReturn(Arrays.asList());

        // When: Getting inventory for non-existent product
        InventoryResponse response = inventoryService.getProductInventory(productId);

        // Then: Should return null
        assertNull(response);
    }

    @Test
    void testReserveInventory_Success() {
        // Given: Successful inventory reservation
        Long productId = 1001L;
        Integer quantity = 10;
        List<Long> batchIds = Arrays.asList(1L, 2L);
        
        when(batchProcessor.allocateFromBatches(productId, quantity, batchIds)).thenReturn(true);

        // When: Reserving inventory
        boolean result = inventoryService.reserveInventory(productId, quantity, batchIds);

        // Then: Should return true and verify handler was called
        assertTrue(result);
        verify(batchProcessor).allocateFromBatches(productId, quantity, batchIds);
    }
}