package com.dominos.inventory.entities;

import com.dominos.inventory.models.ProductCategoryDto;
import jakarta.persistence.*;
import lombok.*;

import java.time.OffsetDateTime;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "inventory_products_categories")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InventoryProductCategory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "description")
    private String description;

    @Column(name = "active", nullable = false)
    private Boolean active = true;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_category_id_parent")
    private InventoryProductCategory parent;

    @OneToMany(mappedBy = "parent", fetch = FetchType.LAZY)
    private List<InventoryProductCategory> subcategories;

    @OneToMany(mappedBy = "category", fetch = FetchType.LAZY)
    private List<InventoryProduct> inventoryProducts;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @Column(name = "created_by", nullable = false)
    private String createdBy;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "updated_by")
    private String updatedBy;

    public ProductCategoryDto toDto() {
        return ProductCategoryDto.fromEntity(this);
    }

    public ProductCategoryDto toDtoWithSubcategories() {
        return ProductCategoryDto.fromEntityWithSubcategories(this);
    }

    public InventoryProductCategory fromProductCategoryDto(ProductCategoryDto dto) {
        return InventoryProductCategory.builder()
                .id(dto.getId())
                .name(dto.getName())
                .description(dto.getDescription())
                .active(dto.getActive())
                .build();
    }
}
