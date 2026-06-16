package com.shopsphere.order.dto;

import com.shopsphere.common.enums.OrderStatus;
import com.shopsphere.common.enums.PaymentMode;
import com.shopsphere.common.enums.PaymentStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderDTO {
    private Long id;
    private Long userId;
    private OrderStatus status;
    private BigDecimal totalAmount;
    private String shippingAddress;
    private String deliveryMethod;
    private PaymentMode paymentMode;
    private PaymentStatus paymentStatus;
    private LocalDateTime placedAt;
    private LocalDateTime createdAt;
    private List<OrderItemDTO> items;
}
