package com.dominos.products.models;

import com.dominos.inventory.models.ProductCategoryDto;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import com.dominos.products.entities.Product;

import java.util.List;

import static com.dominos.products.utils.AppUtils.parseDateToString;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ProductDto {
    private Long id;
    private String name;
    private String description;
    private List<String> tags;
    private String createdAt;
    private String updatedAt;
    private String createdBy;
    private String updatedBy;
    private String brand;
    private Float price;
    private String imageUrl;
    private ProductCategoryDto category;
    private List<ProductVariantDto> productVariants;
    private Boolean active;

    public ProductDto(Product product) {
        this.id = product.getId();
        this.name = product.getName();
        this.description = product.getDescription();
        this.price = product.getPrice();
        this.imageUrl = product.getImageUrl();

        String entityTags = product.getTags();
        List<String> tags = List.of();
        if (entityTags != null && !entityTags.trim().isEmpty()) {
            tags = List.of(entityTags.split("\\|"));
        }

        this.tags = tags;
        this.createdAt = parseDateToString(product.getCreatedAt());
        this.updatedAt = parseDateToString(product.getUpdatedAt());
        this.createdBy = product.getCreatedBy();
        this.updatedBy = product.getUpdatedBy();
        this.brand = product.getBrand();
        this.active = product.getActive();
        this.category = product.getCategory() != null ?
            new ProductCategoryDto().fromProductCategory(product.getCategory()) : null;
        if (product.getProductVariants() != null) {
            this.productVariants = product.getProductVariants()
                    .stream()
                    .map(variant -> new ProductVariantDto().fromProductVariant(variant))
                    .toList();
        }
    }

    public ProductDto fromProduct(Product product) {
        this.id = product.getId();
        this.name = product.getName();
        this.description = product.getDescription();
        this.price = product.getPrice();
        this.imageUrl = product.getImageUrl();

        String entityTags = product.getTags();
        List<String> tags = List.of();
        if (entityTags != null && !entityTags.trim().isEmpty()) {
            tags = List.of(entityTags.split("\\|"));
        }

        this.tags = tags;
        this.createdAt = parseDateToString(product.getCreatedAt());
        this.updatedAt = parseDateToString(product.getUpdatedAt());
        this.createdBy = product.getCreatedBy();
        this.updatedBy = product.getUpdatedBy();
        this.brand = product.getBrand();
        this.active = product.getActive();
        this.category = product.getCategory() != null ?
            new ProductCategoryDto().fromProductCategory(product.getCategory()) : null;
        if (product.getProductVariants() != null) {
            this.productVariants = product.getProductVariants()
                    .stream()
                    .map(variant -> new ProductVariantDto().fromProductVariant(variant))
                    .toList();
        }
        return this;
    }
}
