package com.shopsphere.common.message;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderCancelledMessage implements Serializable {
    private String messageId;
    private Long orderId;
    private Long userId;
    private String cancelledBy;
    private String reason;
    private List<OrderItemMessage> items;
    private LocalDateTime cancelledAt;
}
