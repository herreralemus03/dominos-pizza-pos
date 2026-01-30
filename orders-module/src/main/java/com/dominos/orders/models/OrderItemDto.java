package com.dominos.orders.models;

import lombok.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderItemDto {

    private Long id;
    private Long orderId;
    private Long sellingProductId;
    private String sellingProductName;
    private String productSku;
    private String productDescription;
    private Integer quantity;
    private BigDecimal unitPrice;
    private BigDecimal subtotal;
    private BigDecimal discountAmount;
    private BigDecimal taxAmount;
    private BigDecimal totalAmount;
    private Long promotionId;
    private String promotionApplied;
    private String status;

    @Builder.Default
    private List<OrderItemOptionDto> options = new ArrayList<>();
}
