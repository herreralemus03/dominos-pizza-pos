package com.dominos.inventory.models;

import com.dominos.inventory.entities.InventoryProduct;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ProductDto {
    private Long id;
    private String name;
    private String description;
    private String uuid;
    private String brand;
    private List<String> tags;
    private Boolean active;
    private ProductCategoryDto category;
    private List<ProductVariantDto> variants;
    private String createdAt;
    private String createdBy;
    private String updatedAt;
    private String updatedBy;

    public static ProductDto fromEntity(InventoryProduct entity) {
        ProductDtoBuilder builder = ProductDto.builder()
                .id(entity.getId())
                .name(entity.getName())
                .description(entity.getDescription())
                .uuid(entity.getUuid())
                .brand(entity.getBrand())
                .active(entity.getActive())
                .createdBy(entity.getCreatedBy())
                .updatedBy(entity.getUpdatedBy());

        if (entity.getTags() != null && !entity.getTags().isEmpty()) {
            builder.tags(List.of(entity.getTags().split("\\|")));
        }

        if (entity.getCategory() != null) {
            builder.category(ProductCategoryDto.fromEntity(entity.getCategory()));
        }

        if (entity.getCreatedAt() != null) {
            builder.createdAt(entity.getCreatedAt().toString());
        }

        if (entity.getUpdatedAt() != null) {
            builder.updatedAt(entity.getUpdatedAt().toString());
        }

        return builder.build();
    }

    public static ProductDto fromEntityWithVariants(InventoryProduct entity) {
        ProductDto dto = fromEntity(entity);
        if (entity.getVariants() != null && !entity.getVariants().isEmpty()) {
            dto.setVariants(
                entity.getVariants().stream()
                    .map(ProductVariantDto::fromEntity)
                    .toList()
            );
        }
        return dto;
    }
}
