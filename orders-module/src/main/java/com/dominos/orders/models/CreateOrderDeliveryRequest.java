package com.dominos.orders.models;

import lombok.*;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateOrderDeliveryRequest {

    private String deliveryAddress;
    private String deliveryCity;
    private String deliveryState;
    private String deliveryZipCode;
    private String deliveryCountry;
    private BigDecimal deliveryLatitude;
    private BigDecimal deliveryLongitude;
    private String deliveryInstructions;
}
