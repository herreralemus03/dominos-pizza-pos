package com.dominos.orders.models;

import lombok.*;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CloseCashSessionRequest {

    private Long closedBy;
    private BigDecimal actualAmount;
    private String notes;
}
