package com.dominos.products.models;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PromotionConditionDto {

    private Long id;
    private Long promotionId;
    private String conditionType;
    private String conditionField;
    private String operator;
    private String conditionValue;
    private BigDecimal numericValue;
    private Boolean isRequired;
    private LocalDateTime createdAt;
}
