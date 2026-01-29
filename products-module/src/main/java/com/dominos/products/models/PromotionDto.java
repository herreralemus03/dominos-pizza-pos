package com.dominos.products.models;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PromotionDto {

    private Long id;
    private String name;
    private String description;
    private String promoCode;
    private String discountType;
    private BigDecimal discountValue;
    private BigDecimal maxDiscountAmount;
    private BigDecimal minPurchaseAmount;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private Integer usageLimit;
    private Integer usageCount;
    private Integer perUserLimit;
    private Boolean isActive;
    private Boolean isStackable;
    private Integer priority;
    private String appliesTo;
    private String customerEligibility;
    private String termsConditions;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<PromotionConditionDto> conditions;
    private List<PromotionProductDto> products;
}
