package com.shopsphere.common.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Details about a product")
public class ProductDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    @Schema(description = "Product ID", example = "1")
    private Long id;
    
    @Schema(description = "Product Name", example = "iPhone 15 Pro")
    private String name;
    
    @Schema(description = "Product Description", example = "Apple flagship with titanium design")
    private String description;
    
    @Schema(description = "Current Price", example = "119999.00")
    private BigDecimal price;
    
    @Schema(description = "Original Price", example = "129999.00")
    private BigDecimal originalPrice;
    
    @Schema(description = "Available Stock", example = "45")
    private int stockQuantity;
    
    @Schema(description = "Product Image URL", example = "https://example.com/iphone.jpg")
    private String imageUrl;
    
    @Schema(description = "Category ID", example = "1")
    private Long categoryId;
    
    @Schema(description = "Category Name", example = "Electronics")
    private String categoryName;
    
    @Schema(description = "Whether the product is featured", example = "true")
    private boolean isFeatured;
    
    @Schema(description = "Whether the product is active", example = "true")
    private boolean isActive;
    
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
