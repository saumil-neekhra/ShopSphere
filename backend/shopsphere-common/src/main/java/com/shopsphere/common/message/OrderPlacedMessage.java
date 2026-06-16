package com.shopsphere.common.message;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderPlacedMessage implements Serializable {
    private String messageId;
    private Long orderId;
    private Long userId;
    private String userEmail;
    private List<OrderItemMessage> items;
    private BigDecimal totalAmount;
    private LocalDateTime placedAt;
}
