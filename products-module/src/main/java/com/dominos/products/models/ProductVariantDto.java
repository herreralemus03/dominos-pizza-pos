package com.dominos.products.models;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.dominos.products.entities.ProductVariant;
import com.dominos.products.utils.AppUtils;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ProductVariantDto {
    private Long id;
    private String sku;
    private String name;
    private String size;
    private Float price;
    private String description;
    private String imageUrl;
    private Boolean active;
    private Integer stock;
    private String createdBy;
    private String updatedBy;
    private String createdAt;
    private String updatedAt;

    public ProductVariantDto(ProductVariant productVariant) {
        this.id = productVariant.getId();
        this.name = productVariant.getName();
        this.description = productVariant.getDescription();
        this.size = productVariant.getSize();
        this.stock = productVariant.getStock();
        this.sku = productVariant.getSku();
        this.imageUrl = productVariant.getImageUrl();
        this.active = productVariant.getActive();
        this.price = productVariant.getPrice();
        this.createdAt = AppUtils.parseDateToString(productVariant.getCreatedAt());
        this.updatedAt = AppUtils.parseDateToString(productVariant.getUpdatedAt());
        this.createdBy = productVariant.getCreatedBy();
        this.updatedBy = productVariant.getUpdatedBy();
    }

    public ProductVariantDto fromProductVariant(ProductVariant productVariant) {
        this.id = productVariant.getId();
        this.name = productVariant.getName();
        this.price = productVariant.getPrice();
        this.size = productVariant.getSize();
        this.stock = productVariant.getStock();
        this.createdAt = AppUtils.parseDateToString(productVariant.getCreatedAt());
        this.updatedAt = AppUtils.parseDateToString(productVariant.getUpdatedAt());
        this.createdBy = productVariant.getCreatedBy();
        this.updatedBy = productVariant.getUpdatedBy();
        this.active = productVariant.getActive();
        this.sku = productVariant.getSku();
        this.description = productVariant.getDescription();
        this.imageUrl = productVariant.getImageUrl();
        return this;
    }
}
