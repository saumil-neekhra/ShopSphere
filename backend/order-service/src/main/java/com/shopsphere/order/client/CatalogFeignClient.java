package com.shopsphere.order.client;

import com.shopsphere.common.dto.ApiResponse;
import com.shopsphere.common.dto.ProductDTO;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import com.shopsphere.order.config.FeignConfig;

@FeignClient(name = "catalog-service", contextId = "catalogFeignClient", fallback = CatalogFeignClientFallback.class, configuration = FeignConfig.class)
public interface CatalogFeignClient {
    
    @GetMapping("/catalog/products/{id}")
    @CircuitBreaker(name = "catalogService")
    @Retry(name = "catalogService")
    ApiResponse<ProductDTO> getProductById(@PathVariable("id") Long id);
    
    @PutMapping("/catalog/products/{id}/reduce-stock")
    @CircuitBreaker(name = "catalogService")
    @Retry(name = "catalogService")
    ApiResponse<Void> reduceStock(@PathVariable("id") Long id, @RequestParam("quantity") int quantity);

    @PutMapping("/catalog/products/{id}/increase-stock")
    @CircuitBreaker(name = "catalogService")
    @Retry(name = "catalogService")
    ApiResponse<Void> increaseStock(@PathVariable("id") Long id, @RequestParam("quantity") int quantity);
    
    @GetMapping("/catalog/products/{id}/stock-check")
    @CircuitBreaker(name = "catalogService")
    @Retry(name = "catalogService")
    ApiResponse<Boolean> checkStock(@PathVariable("id") Long id, @RequestParam("quantity") int quantity);
}
