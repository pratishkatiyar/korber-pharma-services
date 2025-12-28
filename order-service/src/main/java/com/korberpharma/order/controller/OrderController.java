package com.korberpharma.order.controller;

import com.korberpharma.order.dto.OrderRequest;
import com.korberpharma.order.dto.OrderResponse;
import com.korberpharma.order.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for order processing operations.
 * Handles order placement with automatic inventory validation and reservation.
 */
@RestController
@RequestMapping("/order")
@Tag(name = "Order Management", description = "APIs for processing customer orders with inventory management")
public class OrderController {
    
    @Autowired
    private OrderService orderService;
    
    /**
     * Places a new customer order.
     * Validates inventory availability and reserves stock using FIFO strategy.
     * Returns success response if order is placed, or error response if insufficient inventory.
     */
    @PostMapping
    @Operation(summary = "Place a new order", 
               description = "Places an order with automatic inventory validation and reservation using FIFO strategy")
    public ResponseEntity<OrderResponse> placeOrder(@RequestBody OrderRequest orderRequest) {
        OrderResponse response = orderService.placeOrder(orderRequest);
        
        // Return 400 Bad Request for failed orders, 200 OK for successful orders
        if ("FAILED".equals(response.getStatus())) {
            return ResponseEntity.badRequest().body(response);
        }
        
        return ResponseEntity.ok(response);
    }
}