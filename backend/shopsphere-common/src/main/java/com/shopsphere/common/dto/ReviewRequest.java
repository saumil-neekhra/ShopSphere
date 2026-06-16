package com.shopsphere.common.dto;

import lombok.Data;

@Data
public class ReviewRequest {
    private String userName;
    private int rating;
    private String comment;
}
