package com.dominos.products.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import com.dominos.products.models.ProductVariantDto;
import com.dominos.products.utils.AppUtils;

import java.util.Date;

@Entity
@Table(name = "products_product_variants")
@AllArgsConstructor
@NoArgsConstructor
public class ProductVariant {

    @Id
    @Getter @Setter
    @Column(name = "id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Getter @Setter
    @Column(name = "sku")
    private String sku;

    @Getter @Setter
    @Column(name = "name")
    private String name;

    @Getter @Setter
    @Column(name = "size")
    private String size;

    @Getter @Setter
    @Column(name = "price")
    private Float price;

    @Getter @Setter
    @Column(name = "description", length = 2000)
    private String description;

    @Getter @Setter
    @Column(name = "image_url")
    private String imageUrl;

    @Getter @Setter
    @Column(name = "active")
    private Boolean active;

    @Getter @Setter
    @Column(name = "stock")
    private Integer stock;

    @Getter @Setter
    @Column(name = "created_by")
    private String createdBy;

    @Getter @Setter
    @Column(name = "updated_by")
    private String updatedBy;

    @Getter @Setter
    @Column(name = "created_at")
    @Temporal(TemporalType.TIMESTAMP)
    private Date createdAt;

    @Getter @Setter
    @Column(name = "updated_at")
    @Temporal(TemporalType.TIMESTAMP)
    private Date updatedAt;

    @ManyToOne
    @Getter @Setter
    @JoinColumn(name = "product_id", referencedColumnName = "id")
    private Product product;

    public ProductVariant(ProductVariantDto dto) {
        this.id = dto.getId();
        this.price = dto.getPrice();
        this.name = dto.getName();
        this.size = dto.getSize();
        this.stock = dto.getStock();
        this.imageUrl = dto.getImageUrl();
        this.sku = dto.getSku();
        this.active = dto.getActive();
        this.description = dto.getDescription();
        this.createdAt = AppUtils.parseStringToDate(dto.getCreatedAt());
        this.updatedAt = AppUtils.parseStringToDate(dto.getUpdatedAt());
        this.createdBy = dto.getCreatedBy();
        this.updatedBy = dto.getUpdatedBy();
    }

    public ProductVariant fromProductVariantDto(ProductVariantDto dto) {
        this.id = dto.getId();
        this.name = dto.getName();
        this.price = dto.getPrice();
        this.size = dto.getSize();
        this.stock = dto.getStock();
        this.createdAt = AppUtils.parseStringToDate(dto.getCreatedAt());
        this.updatedAt = AppUtils.parseStringToDate(dto.getUpdatedAt());
        this.createdBy = dto.getCreatedBy();
        this.updatedBy = dto.getUpdatedBy();
        this.active = dto.getActive();
        this.sku = dto.getSku();
        this.description = dto.getDescription();
        this.imageUrl = dto.getImageUrl();
        return this;
    }

    public ProductVariantDto toDto() {
        return ProductVariantDto.builder()
                .id(this.id)
                .name(this.name)
                .description(this.description)
                .price(this.price)
                .size(this.size)
                .stock(this.stock)
                .imageUrl(this.imageUrl)
                .sku(this.sku)
                .active(this.active)
                .createdAt(AppUtils.parseDateToString(this.createdAt))
                .createdBy(this.createdBy)
                .updatedAt(AppUtils.parseDateToString(this.updatedAt))
                .updatedBy(this.updatedBy)
                .build();
    }
}
