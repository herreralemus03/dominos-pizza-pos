package com.dominos.orders.models;

import lombok.*;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderItemOptionDto {

    private Long id;
    private Long sellingProductOptionId;
    private String optionGroup;
    private String optionName;
    private Integer quantity;
    private BigDecimal unitPrice;
    private BigDecimal subtotal;
}
