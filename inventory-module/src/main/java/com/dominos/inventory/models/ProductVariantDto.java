package com.dominos.inventory.models;

import com.dominos.inventory.entities.InventoryProductVariant;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ProductVariantDto {
    private Long id;
    private String name;
    private BigDecimal price;
    private String description;
    private Integer stock;
    private Integer minStock;
    private Integer maxStock;
    private String imageSrc;
    private String tags;
    private String janCode;
    private String sku;
    private BigDecimal weight;
    private Long weightUnitId;
    private String weightUnitName;
    private Boolean active;
    private Long productId;
    private String createdAt;
    private String createdBy;
    private String updatedAt;
    private String updatedBy;

    public static ProductVariantDto fromEntity(InventoryProductVariant entity) {
        ProductVariantDtoBuilder builder = ProductVariantDto.builder()
                .id(entity.getId())
                .name(entity.getName())
                .price(entity.getPrice())
                .description(entity.getDescription())
                .stock(entity.getStock())
                .minStock(entity.getMinStock())
                .maxStock(entity.getMaxStock())
                .imageSrc(entity.getImageSrc())
                .tags(entity.getTags())
                .janCode(entity.getJanCode())
                .sku(entity.getSku())
                .weight(entity.getWeight())
                .active(entity.getActive())
                .createdBy(entity.getCreatedBy())
                .updatedBy(entity.getUpdatedBy());

        if (entity.getWeightUnit() != null) {
            builder.weightUnitId(entity.getWeightUnit().getId());
            builder.weightUnitName(entity.getWeightUnit().getName());
        }

        if (entity.getInventoryProduct() != null) {
            builder.productId(entity.getInventoryProduct().getId());
        }

        if (entity.getCreatedAt() != null) {
            builder.createdAt(entity.getCreatedAt().toString());
        }

        if (entity.getUpdatedAt() != null) {
            builder.updatedAt(entity.getUpdatedAt().toString());
        }

        return builder.build();
    }
}
