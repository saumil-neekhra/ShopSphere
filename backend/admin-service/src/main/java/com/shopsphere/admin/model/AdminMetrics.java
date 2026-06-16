package com.shopsphere.admin.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "dashboard_metrics")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AdminMetrics {
    @Id
    private String id; // e.g. "SINGLETON"
    
    private Long targetTotalOrders;
    private Long targetTotalUsers;
    private Double targetTotalRevenue;
    private Integer lowStockAlertsCount;
}
