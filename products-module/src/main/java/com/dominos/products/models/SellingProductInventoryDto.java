package com.dominos.products.models;

import lombok.*;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SellingProductInventoryDto {

    private Long id;
    private Long sellingProductId;
    private String sellingProductName;
    private Long locationId;
    private String locationName;
    private Long warehouseId;
    private String warehouseName;
    private Integer availableQuantity;
    private Integer reservedQuantity;
    private Integer damagedQuantity;
    private Integer inTransitQuantity;
    private Integer totalQuantity;
    private String binLocation;
    private String aisle;
    private String shelf;
    private LocalDateTime lastCountedAt;
    private LocalDateTime lastRestockedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
