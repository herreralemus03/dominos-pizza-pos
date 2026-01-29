package com.dominos.orders.models;

import lombok.*;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OpenCashSessionRequest {

    private Long userId;
    private String userName;
    private BigDecimal initialAmount;
    private String notes;
}
