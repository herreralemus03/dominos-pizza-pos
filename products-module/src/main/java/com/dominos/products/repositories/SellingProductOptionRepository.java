package com.dominos.products.repositories;

import com.dominos.products.entities.SellingProductOption;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SellingProductOptionRepository extends JpaRepository<SellingProductOption, Long> {

    List<SellingProductOption> findBySellingProductId(Long sellingProductId);

    List<SellingProductOption> findBySellingProductIdAndActiveTrue(Long sellingProductId);

    List<SellingProductOption> findBySellingProductIdAndOptionGroup(Long sellingProductId, String optionGroup);

    @Query("SELECT DISTINCT o.optionGroup FROM SellingProductOption o WHERE o.sellingProduct.id = :productId AND o.active = true")
    List<String> findOptionGroupsByProductId(@Param("productId") Long productId);

    @Query("SELECT o FROM SellingProductOption o WHERE o.sellingProduct.id = :productId AND o.active = true ORDER BY o.optionGroup, o.displayOrder")
    List<SellingProductOption> findActiveOptionsByProductIdOrdered(@Param("productId") Long productId);
}
