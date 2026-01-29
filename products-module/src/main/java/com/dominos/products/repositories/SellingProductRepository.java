package com.dominos.products.repositories;

import com.dominos.products.entities.SellingProduct;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface SellingProductRepository extends JpaRepository<SellingProduct, Long> {

    List<SellingProduct> findByActiveTrue();

    List<SellingProduct> findByIsFeaturedTrue();

    List<SellingProduct> findByCategory(String category);

    List<SellingProduct> findByCategoryAndActiveTrue(String category);

    @Query("SELECT sp FROM SellingProduct sp WHERE sp.active = true AND sp.stockQuantity > 0")
    List<SellingProduct> findAvailableProducts();

    @Query("SELECT sp FROM SellingProduct sp WHERE sp.stockQuantity <= sp.reorderPoint")
    List<SellingProduct> findProductsBelowReorderPoint();

    @Query("SELECT sp FROM SellingProduct sp WHERE sp.stockQuantity <= sp.minStockLevel")
    List<SellingProduct> findLowStockProducts();

    @Query("SELECT sp FROM SellingProduct sp WHERE sp.name LIKE %:keyword% OR sp.description LIKE %:keyword% OR sp.tags LIKE %:keyword%")
    List<SellingProduct> searchProducts(@Param("keyword") String keyword);

    @Query("SELECT sp FROM SellingProduct sp WHERE sp.sellingPrice BETWEEN :minPrice AND :maxPrice")
    List<SellingProduct> findByPriceRange(@Param("minPrice") BigDecimal minPrice, @Param("maxPrice") BigDecimal maxPrice);

}
