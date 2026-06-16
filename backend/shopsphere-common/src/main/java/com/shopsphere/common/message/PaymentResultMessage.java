package com.shopsphere.common.message;

import com.shopsphere.common.enums.PaymentMode;
import com.shopsphere.common.enums.PaymentStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentResultMessage implements Serializable {
    private String messageId;
    private Long orderId;
    private PaymentMode paymentMode;
    private String transactionId;
    private BigDecimal amount;
    private PaymentStatus status;
    private String failureReason;
    private LocalDateTime processedAt;
}
