package com.korberpharma.order.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDate;

/**
 * Entity representing a customer order.
 * Tracks order details including product, quantity, status, and order date.
 */
@Entity
@Table(name = "orders")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Order {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "order_id")
    private Long orderId;
    
    @Column(name = "product_id", nullable = false)
    private Long productId;
    
    @Column(name = "product_name", nullable = false)
    private String productName;
    
    @Column(name = "quantity", nullable = false)
    private Integer quantity;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private OrderStatus status;
    
    @Column(name = "order_date", nullable = false)
    private LocalDate orderDate;
    
    /**
     * Possible order statuses in the order lifecycle.
     */
    public enum OrderStatus {
        PLACED,    // Order has been placed and inventory reserved
        SHIPPED,   // Order has been shipped to customer
        DELIVERED  // Order has been delivered to customer
    }
}