package com.dominos.inventory.repositories;

import com.dominos.inventory.entities.InventoryProductCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InventoryProductCategoryRepository extends JpaRepository<InventoryProductCategory, Long> {

    List<InventoryProductCategory> findByActiveTrue();

    List<InventoryProductCategory> findByParentIsNull();

    List<InventoryProductCategory> findByParentId(Long parentId);

    List<InventoryProductCategory> findByParentIsNullAndActiveTrue();
}
