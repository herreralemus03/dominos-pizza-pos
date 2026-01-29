package com.dominos.products.entities;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "products_promotion_products")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PromotionProduct {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "promotion_id", nullable = false)
    private Promotion promotion;

    @Column(name = "product_id", nullable = false)
    private Long productId;

    @Column(name = "product_name")
    private String productName;

    @Column(name = "discount_override", precision = 10, scale = 2)
    private BigDecimal discountOverride;

    @Column(name = "quantity_required")
    private Integer quantityRequired;

    @Column(name = "quantity_free")
    private Integer quantityFree;

    @Column(name = "is_included")
    private Boolean isIncluded; // true = product gets discount, false = product excluded

    @Column(name = "created_at")
    private LocalDateTime createdAt;
}
