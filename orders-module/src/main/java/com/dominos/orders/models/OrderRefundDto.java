package com.dominos.orders.models;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderRefundDto {

    private Long id;
    private Long orderId;
    private Long paymentId;
    private BigDecimal refundAmount;
    private String refundReason;
    private String refundType;
    private String refundStatus;
    private String transactionId;
    private Long processedBy;
    private LocalDateTime processedAt;
    private String notes;
}
