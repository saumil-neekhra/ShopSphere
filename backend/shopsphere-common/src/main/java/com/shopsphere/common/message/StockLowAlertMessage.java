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
public class StockLowAlertMessage implements Serializable {
    private String messageId;
    private Long productId;
    private String productName;
    private int currentStock;
    private int threshold;
    private LocalDateTime detectedAt;
}
