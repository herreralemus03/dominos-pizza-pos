package com.dominos.products.repositories;

import com.dominos.products.entities.Promotion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface PromotionRepository extends JpaRepository<Promotion, Long> {

    Optional<Promotion> findByPromoCode(String promoCode);

    List<Promotion> findByIsActiveTrue();

    @Query("SELECT p FROM Promotion p WHERE p.isActive = true AND p.startDate <= :now AND (p.endDate IS NULL OR p.endDate >= :now)")
    List<Promotion> findActivePromotions(@Param("now") LocalDateTime now);

    @Query("SELECT p FROM Promotion p WHERE p.isActive = true AND p.startDate <= :now AND (p.endDate IS NULL OR p.endDate >= :now) AND (p.usageLimit IS NULL OR p.usageCount < p.usageLimit)")
    List<Promotion> findAvailablePromotions(@Param("now") LocalDateTime now);

    @Query("SELECT p FROM Promotion p WHERE p.promoCode = :promoCode AND p.isActive = true AND p.startDate <= :now AND (p.endDate IS NULL OR p.endDate >= :now)")
    Optional<Promotion> findValidPromoCode(@Param("promoCode") String promoCode, @Param("now") LocalDateTime now);

    List<Promotion> findByDiscountType(String discountType);

    @Query("SELECT p FROM Promotion p WHERE p.endDate < :now AND p.isActive = true")
    List<Promotion> findExpiredPromotions(@Param("now") LocalDateTime now);

    @Query("SELECT p FROM Promotion p ORDER BY p.priority DESC, p.createdAt DESC")
    List<Promotion> findAllOrderedByPriority();
}
