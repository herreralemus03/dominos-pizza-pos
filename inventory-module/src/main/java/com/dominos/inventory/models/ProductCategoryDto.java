package com.dominos.inventory.models;

import com.dominos.inventory.entities.InventoryProductCategory;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.*;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ProductCategoryDto {
    private Long id;
    private String name;
    private String description;
    private Boolean active;
    private Long parentId;
    private List<ProductCategoryDto> subcategories;

    public static ProductCategoryDto fromEntity(InventoryProductCategory entity) {
        return ProductCategoryDto.builder()
                .id(entity.getId())
                .name(entity.getName())
                .description(entity.getDescription())
                .active(entity.getActive())
                .parentId(entity.getParent() != null ? entity.getParent().getId() : null)
                .build();
    }

    public static ProductCategoryDto fromEntityWithSubcategories(InventoryProductCategory entity) {
        ProductCategoryDto dto = fromEntity(entity);
        if (entity.getSubcategories() != null && !entity.getSubcategories().isEmpty()) {
            dto.setSubcategories(
                entity.getSubcategories().stream()
                    .map(ProductCategoryDto::fromEntity)
                    .toList()
            );
        }
        return dto;
    }

    public ProductCategoryDto fromProductCategory(InventoryProductCategory category) {
        return ProductCategoryDto.builder()
                .id(category.getId())
                .name(category.getName())
                .description(category.getDescription())
                .active(category.getActive())
                .parentId(category.getParent() != null ? category.getParent().getId() : null)
                .build();
    }

    public InventoryProductCategory toEntity() {
        InventoryProductCategory inventoryProductCategory = new InventoryProductCategory();
        inventoryProductCategory.setId(this.id);
        inventoryProductCategory.setName(this.name);
        inventoryProductCategory.setDescription(this.description);
        inventoryProductCategory.setActive(this.active != null ? this.active : true);
        return inventoryProductCategory;
    }
}
