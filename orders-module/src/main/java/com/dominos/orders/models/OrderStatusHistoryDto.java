package com.dominos.orders.models;

import lombok.*;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderStatusHistoryDto {

    private Long id;
    private Long orderId;
    private String previousStatus;
    private String newStatus;
    private Long changedBy;
    private String changedByName;
    private String changeReason;
    private String notes;
    private LocalDateTime createdAt;
}
