package com.korberpharma.order.controller;

import com.korberpharma.order.client.InventoryServiceClient;
import com.korberpharma.order.dto.InventoryResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.util.Arrays;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

/**
 * Integration tests for OrderController.
 * Tests the complete order placement flow with mocked inventory service.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class OrderControllerIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @MockBean
    private InventoryServiceClient inventoryServiceClient;

    @Test
    void testPlaceOrder_Success() throws Exception {
        // Mock inventory response with available stock
        InventoryResponse inventoryResponse = new InventoryResponse(1002L, "Smartphone", 
            Arrays.asList(
                new InventoryResponse.BatchInfo(9L, 29, "2026-05-31"),
                new InventoryResponse.BatchInfo(10L, 83, "2026-11-15")
            ));
        
        when(inventoryServiceClient.getProductInventory(1002L)).thenReturn(inventoryResponse);
        when(inventoryServiceClient.reserveInventory(eq(1002L), eq(3), any())).thenReturn(true);

        // Create order request
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        String requestBody = "{\"productId\": 1002, \"quantity\": 3}";
        HttpEntity<String> request = new HttpEntity<>(requestBody, headers);

        // Place order
        ResponseEntity<Map> response = restTemplate.postForEntity("/order", request, Map.class);

        // Verify successful order placement
        assertEquals(200, response.getStatusCodeValue());
        Map<String, Object> body = response.getBody();
        assertNotNull(body);
        assertEquals(1002, body.get("productId"));
        assertEquals("Smartphone", body.get("productName"));
        assertEquals(3, body.get("quantity"));
        assertEquals("PLACED", body.get("status"));
    }

    @Test
    void testPlaceOrder_ProductNotFound() throws Exception {
        // Mock inventory service to return null (product not found)
        when(inventoryServiceClient.getProductInventory(9999L)).thenReturn(null);

        // Create order request for non-existent product
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        String requestBody = "{\"productId\": 9999, \"quantity\": 3}";
        HttpEntity<String> request = new HttpEntity<>(requestBody, headers);

        // Attempt to place order
        ResponseEntity<Map> response = restTemplate.postForEntity("/order", request, Map.class);

        // Verify order failure
        assertEquals(400, response.getStatusCodeValue());
        Map<String, Object> body = response.getBody();
        assertNotNull(body);
        assertEquals("FAILED", body.get("status"));
        assertEquals("Product not found", body.get("message"));
    }
}