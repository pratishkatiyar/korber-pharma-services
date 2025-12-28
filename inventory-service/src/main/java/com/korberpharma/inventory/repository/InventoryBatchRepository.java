package com.korberpharma.inventory.repository;

import com.korberpharma.inventory.entity.InventoryBatch;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InventoryBatchRepository extends JpaRepository<InventoryBatch, Long> {
    
    @Query("SELECT ib FROM InventoryBatch ib WHERE ib.productId = :productId ORDER BY ib.expiryDate ASC")
    List<InventoryBatch> findByProductIdOrderByExpiryDateAsc(@Param("productId") Long productId);
    
    @Query("SELECT ib FROM InventoryBatch ib WHERE ib.productId = :productId AND ib.quantity > 0 ORDER BY ib.expiryDate ASC")
    List<InventoryBatch> findAvailableBatchesByProductId(@Param("productId") Long productId);
}