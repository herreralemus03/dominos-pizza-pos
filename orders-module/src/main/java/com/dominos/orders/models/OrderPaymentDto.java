package com.dominos.orders.models;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderPaymentDto {

    private Long id;
    private Long orderId;
    private Long paymentMethodId;
    private String paymentMethodName;
    private BigDecimal amount;
    private String currency;
    private String transactionId;
    private String authorizationCode;
    private String paymentStatus;
    private LocalDateTime paymentDate;
    private String cardLastFour;
    private String cardBrand;
    private String receiptUrl;
    private String notes;
    private Long cashSessionId;

}
