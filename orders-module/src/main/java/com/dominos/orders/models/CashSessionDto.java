package com.dominos.orders.models;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CashSessionDto {

    private Long id;
    private Long userId;
    private String userName;
    private LocalDateTime openedAt;
    private LocalDateTime closedAt;
    private BigDecimal initialAmount;
    private BigDecimal expectedAmount;
    private BigDecimal actualAmount;
    private BigDecimal difference;
    private BigDecimal totalSales;
    private BigDecimal totalTaxes;
    private BigDecimal totalRefunds;
    private BigDecimal cashPayments;
    private BigDecimal cardPayments;
    private String status;
    private String notes;
    private Long closedBy;
}
