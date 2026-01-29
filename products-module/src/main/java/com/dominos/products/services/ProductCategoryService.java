package com.dominos.products.services;

import com.dominos.inventory.repositories.InventoryProductCategoryRepository;
import com.dominos.inventory.entities.InventoryProductCategory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.dominos.inventory.models.ProductCategoryDto;

import java.util.List;

@Service
public class ProductCategoryService {

    private final InventoryProductCategoryRepository inventoryProductCategoryRepository;

    public ProductCategoryService(InventoryProductCategoryRepository inventoryProductCategoryRepository) {
        this.inventoryProductCategoryRepository = inventoryProductCategoryRepository;
    }

    @Transactional(readOnly = true)
    public List<ProductCategoryDto> findAll() {
        return inventoryProductCategoryRepository.findAll()
                .stream()
                .map(InventoryProductCategory::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ProductCategoryDto> findAllActive() {
        return inventoryProductCategoryRepository.findByActiveTrue()
                .stream()
                .map(InventoryProductCategory::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ProductCategoryDto> findRootCategories() {
        return inventoryProductCategoryRepository.findByParentIsNull()
                .stream()
                .map(InventoryProductCategory::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ProductCategoryDto> findSubcategories(Long parentId) {
        return inventoryProductCategoryRepository.findByParentId(parentId)
                .stream()
                .map(InventoryProductCategory::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProductCategoryDto findById(Long id) {
        InventoryProductCategory category = inventoryProductCategoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Category not found with id: " + id));
        return category.toDto();
    }

    @Transactional
    public ProductCategoryDto create(ProductCategoryDto dto) {
        InventoryProductCategory entity = new InventoryProductCategory();
        entity.fromProductCategoryDto(dto);
        entity.setId(null);

        if (dto.getId() != null) {
            inventoryProductCategoryRepository.findById(dto.getId())
                    .ifPresent(entity::setParent);
        }

        InventoryProductCategory saved = inventoryProductCategoryRepository.save(entity);
        return saved.toDto();
    }

    @Transactional
    public ProductCategoryDto update(Long id, ProductCategoryDto dto) {
        InventoryProductCategory entity = inventoryProductCategoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Category not found with id: " + id));

        entity.setName(dto.getName());
        entity.setDescription(dto.getDescription());
        entity.setActive(dto.getActive());

        InventoryProductCategory saved = inventoryProductCategoryRepository.save(entity);
        return saved.toDto();
    }

    @Transactional
    public void delete(Long id) {
        InventoryProductCategory entity = inventoryProductCategoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Category not found with id: " + id));
        inventoryProductCategoryRepository.delete(entity);
    }

    @Transactional
    public ProductCategoryDto changeStatus(Long id, Boolean active) {
        InventoryProductCategory entity = inventoryProductCategoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Category not found with id: " + id));
        entity.setActive(active);
        InventoryProductCategory saved = inventoryProductCategoryRepository.save(entity);
        return saved.toDto();
    }
}
