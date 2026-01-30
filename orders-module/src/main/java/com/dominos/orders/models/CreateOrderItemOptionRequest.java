package com.dominos.orders.models;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateOrderItemOptionRequest {

    /**
     * ID de la opción del catálogo (SellingProductOption)
     */
    private Long sellingProductOptionId;

    /**
     * Cantidad de esta opción (default: 1)
     */
    private Integer quantity;
}
