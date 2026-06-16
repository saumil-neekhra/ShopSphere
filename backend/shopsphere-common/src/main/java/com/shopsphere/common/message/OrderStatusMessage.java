package com.shopsphere.common.message;

import com.shopsphere.common.enums.OrderStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderStatusMessage implements Serializable {
    private String messageId;
    private Long orderId;
    private OrderStatus newStatus;
}
