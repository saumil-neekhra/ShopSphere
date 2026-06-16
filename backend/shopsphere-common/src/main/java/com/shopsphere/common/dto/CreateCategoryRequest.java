package com.shopsphere.common.dto;

import lombok.Data;

@Data
public class CreateCategoryRequest {
    private String name;
    private String description;
    private String imageUrl;
    private boolean isActive = true;
}
