package com.dominos.orders.models;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderDto {

    private Long id;
    private String orderNumber;
    private Long userId;
    private String userName;
    private BigDecimal subtotal;
    private BigDecimal taxAmount;
    private BigDecimal shippingCost;
    private BigDecimal discountAmount;
    private BigDecimal totalAmount;
    private Long promotionId;
    private String promoCode;
    private String status;
    private String orderType;
    private String paymentStatus;
    private String customerName;
    private String customerEmail;
    private String customerPhone;
    private String customerNotes;
    private String internalNotes;
    private Long cashSessionId;
    private LocalDateTime orderDate;
    private LocalDateTime completedAt;
    private LocalDateTime cancelledAt;
    private List<OrderItemDto> items;
    private OrderDeliveryDto delivery;
    private List<OrderPaymentDto> payments;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
