package com.dominos.products.models;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PromotionProductDto {

    private Long id;
    private Long promotionId;
    private Long productId;
    private String productName;
    private BigDecimal discountOverride;
    private Integer quantityRequired;
    private Integer quantityFree;
    private Boolean isIncluded;
    private LocalDateTime createdAt;
}
