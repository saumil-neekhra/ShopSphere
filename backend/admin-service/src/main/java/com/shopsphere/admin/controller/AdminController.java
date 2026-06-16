package com.shopsphere.admin.controller;

import com.shopsphere.admin.entity.LowStockAlert;
import com.shopsphere.admin.feign.OrderFeignClient;
import com.shopsphere.admin.model.AdminMetrics;
import com.shopsphere.admin.repository.LowStockAlertRepository;
import com.shopsphere.admin.repository.MetricsRepository;
import com.shopsphere.common.dto.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final MetricsRepository metricsRepository;
    private final LowStockAlertRepository lowStockAlertRepository;
    private final OrderFeignClient orderFeignClient;

    @GetMapping("/dashboard/metrics")
    public ResponseEntity<ApiResponse<AdminMetrics>> getDashboardMetrics() {
        AdminMetrics metrics = metricsRepository.findById("SINGLETON")
                .orElse(new AdminMetrics("SINGLETON", 0L, 0L, 0.0, 0));
        return ResponseEntity.ok(ApiResponse.success(metrics, "Metrics fetched"));
    }

    @PostMapping("/dashboard/metrics/sync")
    public ResponseEntity<ApiResponse<AdminMetrics>> syncMetrics() {
        AdminMetrics metrics = metricsRepository.findById("SINGLETON")
                .orElse(new AdminMetrics("SINGLETON", 0L, 0L, 0.0, 0));
        
        try {
            ApiResponse<java.util.Map<String, Object>> summaryRes = orderFeignClient.getOrderSummary();
            if (summaryRes.getData() != null) {
                java.util.Map<String, Object> data = summaryRes.getData();
                metrics.setTargetTotalOrders(((Number) data.get("totalOrders")).longValue());
                metrics.setTargetTotalRevenue(((Number) data.get("totalRevenue")).doubleValue());
            }
        } catch (Exception e) {
            System.err.println("Failed to sync metrics from order-service: " + e.getMessage());
        }
        
        metrics = metricsRepository.save(metrics);
        return ResponseEntity.ok(ApiResponse.success(metrics, "Metrics synchronized with real-time data"));
    }

    /**
     * Returns the list of active (unresolved) low-stock alerts with full product details.
     */
    @GetMapping("/dashboard/low-stock-alerts")
    public ResponseEntity<ApiResponse<List<LowStockAlert>>> getLowStockAlerts() {
        List<LowStockAlert> alerts = lowStockAlertRepository.findByResolvedFalseOrderByDetectedAtDesc();
        return ResponseEntity.ok(ApiResponse.success(alerts, "Low stock alerts fetched"));
    }

    /**
     * Mark a low-stock alert as resolved (e.g., after admin restocks the product).
     */
    @PatchMapping("/dashboard/low-stock-alerts/{id}/resolve")
    public ResponseEntity<ApiResponse<Void>> resolveAlert(@PathVariable Long id) {
        lowStockAlertRepository.findById(id).ifPresent(alert -> {
            alert.setResolved(true);
            lowStockAlertRepository.save(alert);
        });
        return ResponseEntity.ok(ApiResponse.success(null, "Alert resolved"));
    }
}
