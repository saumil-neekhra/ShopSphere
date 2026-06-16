package com.shopsphere.common.message;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StockRestockedMessage implements Serializable {
    private String messageId;
    private Long productId;
    private int currentStock;
    private LocalDateTime restockedAt;
}
