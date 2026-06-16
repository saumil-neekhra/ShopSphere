package com.shopsphere.admin.repository;

import com.shopsphere.admin.model.AdminMetrics;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MetricsRepository extends JpaRepository<AdminMetrics, String> {
}
