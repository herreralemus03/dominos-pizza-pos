package com.dominos.products.models;

import lombok.*;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SellingProductOptionDto {

    private Long id;
    private Long sellingProductId;
    private String optionGroup;
    private String optionName;
    private BigDecimal additionalPrice;
    private Boolean isDefault;
    private Boolean active;
    private Integer displayOrder;
}
