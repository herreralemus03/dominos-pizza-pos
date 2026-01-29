package com.dominos.products.models;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SellingProductDto {

    private Long id;
    private String name;
    private String description;
    private String sku;
    private String barcode;
    private String category;
    private BigDecimal basePrice;
    private BigDecimal sellingPrice;
    private BigDecimal costPrice;
    private BigDecimal taxRate;
    private Boolean isTaxable;
    private String imageUrl;
    private Boolean isActive;
    private Boolean isFeatured;
    private Integer stockQuantity;
    private Integer minStockLevel;
    private Integer maxStockLevel;
    private Integer reorderPoint;
    private BigDecimal weight;
    private String weightUnit;
    private String dimensions;
    private String manufacturer;
    private String brand;
    private String tags;
    private Integer sortOrder;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<SellingProductOptionDto> options;
}
