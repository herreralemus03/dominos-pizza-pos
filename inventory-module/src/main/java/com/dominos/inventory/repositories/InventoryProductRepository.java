package com.dominos.inventory.repositories;

import com.dominos.inventory.entities.InventoryProduct;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface InventoryProductRepository extends JpaRepository<InventoryProduct, Long> {

    List<InventoryProduct> findByActiveTrue();

    Page<InventoryProduct> findByActiveTrue(Pageable pageable);

    Page<InventoryProduct> findByCategoryId(Long categoryId, Pageable pageable);

    @Query("""
        SELECT p FROM InventoryProduct p
        WHERE LOWER(p.name) LIKE LOWER(CONCAT('%', :searchQuery, '%'))
        AND (:categoryId IS NULL OR p.category.id = :categoryId)
        AND p.createdAt BETWEEN :startDate AND :endDate
        AND (:active IS NULL OR p.active = :active)
    """)
    Page<InventoryProduct> findAllWithFilters(
            @Param("searchQuery") String searchQuery,
            @Param("categoryId") Long categoryId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            @Param("active") Boolean active,
            Pageable pageable
    );

    Page<InventoryProduct> findByNameContainingIgnoreCase(String name, Pageable pageable);

    @Query("SELECT p FROM InventoryProduct p WHERE LOWER(p.name) LIKE LOWER(CONCAT('%', :query, '%'))")
    Page<InventoryProduct> searchByName(@Param("query") String query, Pageable pageable);

    @Query("SELECT p FROM InventoryProduct p WHERE p.category.id = :categoryId AND p.active = true")
    Page<InventoryProduct> findActiveByCategoryId(@Param("categoryId") Long categoryId, Pageable pageable);

    @Query("""
        SELECT p FROM InventoryProduct p
        WHERE (:query IS NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%', :query, '%')))
        AND (:categoryId IS NULL OR p.category.id = :categoryId)
        AND (:active IS NULL OR p.active = :active)
    """)
    Page<InventoryProduct> findWithFilters(
            @Param("query") String query,
            @Param("categoryId") Long categoryId,
            @Param("active") Boolean active,
            Pageable pageable
    );
}
