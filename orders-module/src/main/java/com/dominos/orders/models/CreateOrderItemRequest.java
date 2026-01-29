package com.dominos.orders.models;

import lombok.*;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateOrderItemRequest {

    private Long sellingProductId;
    private String sellingProductName;
    private Integer quantity;
    private BigDecimal unitPrice;
}
