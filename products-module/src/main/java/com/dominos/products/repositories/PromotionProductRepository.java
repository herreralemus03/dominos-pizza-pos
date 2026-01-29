package com.dominos.products.repositories;

import com.dominos.products.entities.PromotionProduct;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PromotionProductRepository extends JpaRepository<PromotionProduct, Long> {

    List<PromotionProduct> findByPromotionId(Long promotionId);

    List<PromotionProduct> findByProductId(Long productId);

    @Query("SELECT pp FROM PromotionProduct pp WHERE pp.promotion.id = :promotionId AND pp.isIncluded = true")
    List<PromotionProduct> findIncludedProductsByPromotion(@Param("promotionId") Long promotionId);

    @Query("SELECT pp FROM PromotionProduct pp WHERE pp.productId = :productId AND pp.promotion.isActive = true")
    List<PromotionProduct> findActivePromotionsByProduct(@Param("productId") Long productId);
}
