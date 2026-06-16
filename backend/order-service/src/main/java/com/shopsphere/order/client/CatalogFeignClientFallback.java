package com.shopsphere.order.client;

import com.shopsphere.common.dto.ApiResponse;
import com.shopsphere.common.dto.ProductDTO;
import org.springframework.stereotype.Component;

@Component
public class CatalogFeignClientFallback implements CatalogFeignClient {

    @Override
    public ApiResponse<ProductDTO> getProductById(Long id) {
        return ApiResponse.error("Catalog service is currently unavailable. Cannot fetch product.");
    }

    @Override
    public ApiResponse<Void> reduceStock(Long id, int quantity) {
        return ApiResponse.error("Catalog service is unavailable. Stock reduction queued.");
    }

    @Override
    public ApiResponse<Boolean> checkStock(Long id, int quantity) {
        return ApiResponse.error("Catalog service is unavailable. Stock check failed.");
    }

    @Override
    public ApiResponse<Void> increaseStock(Long id, int quantity) {
        return ApiResponse.error("Catalog service is unavailable. Stock increase queued.");
    }
}
