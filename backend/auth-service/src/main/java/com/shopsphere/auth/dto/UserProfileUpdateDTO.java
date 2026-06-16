package com.shopsphere.auth.dto;

import lombok.Data;

@Data
public class UserProfileUpdateDTO {
    private String name;
    private String phone;
    private String gender;
    private String address;
}
