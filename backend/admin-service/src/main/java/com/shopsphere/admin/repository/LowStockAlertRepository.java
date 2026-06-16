package com.shopsphere.admin.repository;

import com.shopsphere.admin.entity.LowStockAlert;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LowStockAlertRepository extends JpaRepository<LowStockAlert, Long> {
    List<LowStockAlert> findByResolvedFalseOrderByDetectedAtDesc();
    boolean existsByProductIdAndResolvedFalse(Long productId);
    List<LowStockAlert> findByProductIdAndResolvedFalse(Long productId);
}
