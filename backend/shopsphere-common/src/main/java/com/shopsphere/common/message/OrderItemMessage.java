package com.shopsphere.common.message;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderItemMessage implements Serializable {
    private Long productId;
    private String productName;
    private int quantity;
    private BigDecimal unitPrice;
}
