package com.shopsphere.order.dto;

import com.shopsphere.common.enums.PaymentMode;
import lombok.Data;

@Data
public class PaymentRequest {
    private PaymentMode mode;
}
