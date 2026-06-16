package com.shopsphere.common.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Product Category information")
public class CategoryDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    @Schema(description = "Category ID", example = "1")
    private Long id;
    
    @Schema(description = "Category Name", example = "Electronics")
    private String name;
    
    @Schema(description = "Category Description", example = "Phones, Laptops, etc.")
    private String description;
    
    @Schema(description = "Category Image URL", example = "https://example.com/electronics.jpg")
    private String imageUrl;
    
    @Schema(description = "Whether the category is active", example = "true")
    private boolean isActive;
    
    private LocalDateTime createdAt;
}
