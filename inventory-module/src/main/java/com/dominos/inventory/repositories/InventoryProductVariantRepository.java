package com.dominos.inventory.repositories;

import com.dominos.inventory.entities.InventoryProductVariant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface InventoryProductVariantRepository extends JpaRepository<InventoryProductVariant, Long> {

    List<InventoryProductVariant> findByActiveTrue();

    Optional<InventoryProductVariant> findBySku(String sku);

    Optional<InventoryProductVariant> findByJanCode(String janCode);

    @Query("SELECT pv FROM InventoryProductVariant pv WHERE pv.stock <= pv.minStock AND pv.active = true")
    List<InventoryProductVariant> findLowStockVariants();

    @Modifying
    @Query("UPDATE InventoryProductVariant pv SET pv.stock = pv.stock + :amount WHERE pv.id = :id")
    void updateStock(@Param("id") Long id, @Param("amount") Integer amount);
}
