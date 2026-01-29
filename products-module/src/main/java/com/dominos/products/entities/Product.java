package com.dominos.products.entities;

import com.dominos.inventory.entities.InventoryProductCategory;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import com.dominos.products.models.ProductDto;
import com.dominos.products.utils.AppUtils;

import java.util.Date;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "products_products")
@AllArgsConstructor
@NoArgsConstructor
public class Product {

    @Id
    @Getter @Setter
    @Column(name = "id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Getter @Setter
    @Column(name = "name")
    private String name;

    @Getter @Setter
    @Column(name = "description")
    private String description;

    @Getter @Setter
    @Column(name = "uuid")
    private UUID uuid;

    @Getter @Setter
    @Column(name = "brand")
    private String brand;

    @Getter @Setter
    @Column(name = "tags")
    private String tags;

    @Getter @Setter
    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "created_at")
    private Date createdAt;

    @Getter @Setter
    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "updated_at")
    private Date updatedAt;

    @Getter @Setter
    @Column(name = "created_by")
    private String createdBy;

    @Getter @Setter
    @Column(name = "updated_by")
    private String updatedBy;

    @Getter @Setter
    @Column(name = "active")
    private Boolean active;

    @Getter @Setter
    @ManyToOne
    @JoinColumn(name = "product_category_id", referencedColumnName = "id")
    private InventoryProductCategory category;

    @Getter @Setter
    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ProductVariant> productVariants;

    @Getter @Setter
    @Column(name = "price")
    private Float price;

    @Getter @Setter
    @Column(name = "image_url")
    private String imageUrl;

    public Product(ProductDto dto) {
        this.id = dto.getId();
        this.name = dto.getName();
        this.description = dto.getDescription();
        this.brand = dto.getBrand();
        this.tags = dto.getTags() != null ? String.join("|", dto.getTags()) : "";
        this.category = dto.getCategory() != null ? dto.getCategory().toEntity() : null;
        this.createdAt = AppUtils.parseStringToDate(dto.getCreatedAt());
        this.createdBy = dto.getCreatedBy();
        this.updatedAt = AppUtils.parseStringToDate(dto.getUpdatedAt());
        this.updatedBy = dto.getUpdatedBy();
        this.active = dto.getActive();
        this.price = dto.getPrice();
        this.imageUrl = dto.getImageUrl();
    }

    public Product fromProductDto(ProductDto dto) {
        this.name = dto.getName();
        this.description = dto.getDescription();
        this.createdAt = AppUtils.parseStringToDate(dto.getCreatedAt());
        this.updatedAt = AppUtils.parseStringToDate(dto.getUpdatedAt());
        this.createdBy = dto.getCreatedBy();
        this.updatedBy = dto.getUpdatedBy();
        this.active = dto.getActive();
        this.brand = dto.getBrand();
        this.tags = dto.getTags() != null ? String.join("|", dto.getTags()) : "";
        this.category = dto.getCategory() != null ? new InventoryProductCategory().fromProductCategoryDto(dto.getCategory()) : null;
        this.price = dto.getPrice();
        this.imageUrl = dto.getImageUrl();
        if (dto.getProductVariants() != null) {
            this.productVariants = dto.getProductVariants()
                    .stream()
                    .map(variant -> new ProductVariant().fromProductVariantDto(variant))
                    .toList();
        }
        return this;
    }

    public ProductDto toDto() {
        return ProductDto.builder()
                .id(this.id)
                .name(this.name)
                .category(category != null ? category.toDto() : null)
                .productVariants(productVariants != null ? productVariants.stream().map(ProductVariant::toDto).toList() : null)
                .brand(this.brand)
                .tags(this.tags != null ? List.of(this.tags.split("\\|")) : List.of())
                .createdAt(AppUtils.parseDateToString(this.createdAt))
                .createdBy(this.createdBy)
                .updatedAt(AppUtils.parseDateToString(this.updatedAt))
                .updatedBy(this.updatedBy)
                .active(this.active)
                .description(this.description)
                .price(this.price)
                .imageUrl(this.imageUrl)
                .build();
    }
}
