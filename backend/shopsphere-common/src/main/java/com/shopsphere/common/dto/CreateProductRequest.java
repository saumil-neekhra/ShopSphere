package com.shopsphere.common.dto;

import lombok.Data;

@Data
public class CreateProductRequest {
    private String name;
    private String description;
    private Double price;
    private Double originalPrice;
    private Integer stockQuantity;
    private String imageUrl;
    private Long categoryId;
    private boolean isFeatured;
    private boolean isActive = true;
}
