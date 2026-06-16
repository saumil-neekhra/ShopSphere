package com.shopsphere.admin.feign;

import com.shopsphere.common.dto.ApiResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import java.util.Map;

@FeignClient(name = "order-service")
public interface OrderFeignClient {
    @GetMapping("/orders/admin/summary")
    ApiResponse<Map<String, Object>> getOrderSummary();
}
