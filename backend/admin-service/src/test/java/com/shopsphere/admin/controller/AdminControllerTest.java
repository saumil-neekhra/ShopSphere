package com.shopsphere.admin.controller;

import com.shopsphere.admin.feign.OrderFeignClient;
import com.shopsphere.admin.model.AdminMetrics;
import com.shopsphere.admin.repository.MetricsRepository;
import com.shopsphere.admin.repository.LowStockAlertRepository;
import com.shopsphere.common.dto.ApiResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;

import java.util.Optional;
import java.util.Map;
import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AdminControllerTest {

    @Mock
    private MetricsRepository metricsRepository;
    @Mock
    private LowStockAlertRepository lowStockAlertRepository;
    @Mock
    private OrderFeignClient orderFeignClient;

    @InjectMocks
    private AdminController adminController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void getDashboardMetrics_Success() {
        AdminMetrics metrics = new AdminMetrics("SINGLETON", 10L, 50L, 5000.0, 5);
        when(metricsRepository.findById("SINGLETON")).thenReturn(Optional.of(metrics));

        ResponseEntity<ApiResponse<AdminMetrics>> response = adminController.getDashboardMetrics();

        assertNotNull(response.getBody());
        assertEquals(10L, response.getBody().getData().getTargetTotalOrders());
    }

    @Test
    void syncMetrics_Success() {
        AdminMetrics metrics = new AdminMetrics("SINGLETON", 0L, 0L, 0.0, 0);
        when(metricsRepository.findById("SINGLETON")).thenReturn(Optional.of(metrics));
        
        Map<String, Object> summaryData = new HashMap<>();
        summaryData.put("totalOrders", 20);
        summaryData.put("totalRevenue", 1000.0);
        
        when(orderFeignClient.getOrderSummary()).thenReturn(ApiResponse.success(summaryData, "Success"));
        when(metricsRepository.save(any())).thenAnswer(i -> i.getArguments()[0]);

        ResponseEntity<ApiResponse<AdminMetrics>> response = adminController.syncMetrics();

        assertNotNull(response.getBody());
        assertEquals(20L, response.getBody().getData().getTargetTotalOrders());
        assertEquals(1000.0, response.getBody().getData().getTargetTotalRevenue());
        verify(metricsRepository, times(1)).save(any());
    }
}
