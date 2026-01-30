package com.dominos.orders.models;

import lombok.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateOrderItemRequest {

    private Long sellingProductId;
    private String sellingProductName;
    private Integer quantity;
    private BigDecimal unitPrice;

    @Builder.Default
    private List<CreateOrderItemOptionRequest> options = new ArrayList<>();
}
