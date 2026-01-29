package com.dominos.orders.models;

import lombok.*;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateOrderRequest {

    private Long userId;
    private String orderType;
    private String customerName;
    private String customerEmail;
    private String customerPhone;
    private String customerNotes;
    private String promoCode;
    private BigDecimal shippingCost;
    private Boolean requiresCashSession;
    private Long cashSessionId;
    private List<CreateOrderItemRequest> items;
    private CreateOrderDeliveryRequest delivery;
}
