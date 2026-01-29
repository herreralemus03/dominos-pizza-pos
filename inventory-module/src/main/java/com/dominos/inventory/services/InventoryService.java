package com.dominos.inventory.services;

import com.dominos.inventory.entities.*;
import com.dominos.inventory.models.*;
import com.dominos.inventory.repositories.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class InventoryService {

    private final BrandRepository brandRepository;
    private final InventoryProductCategoryRepository categoryRepository;
    private final InventoryProductRepository inventoryProductRepository;
    private final InventoryProductVariantRepository variantRepository;
    private final StockMovementLogRepository stockMovementRepository;

    public InventoryService(
            BrandRepository brandRepository,
            InventoryProductCategoryRepository categoryRepository,
            InventoryProductRepository inventoryProductRepository,
            InventoryProductVariantRepository variantRepository,
            StockMovementLogRepository stockMovementRepository
    ) {
        this.brandRepository = brandRepository;
        this.categoryRepository = categoryRepository;
        this.inventoryProductRepository = inventoryProductRepository;
        this.variantRepository = variantRepository;
        this.stockMovementRepository = stockMovementRepository;
    }

    // ==================== Brands ====================

    @Transactional(readOnly = true)
    public List<BrandDto> getAllBrands() {
        return brandRepository.findAll().stream()
                .map(BrandDto::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<BrandDto> getActiveBrands() {
        return brandRepository.findByActiveTrue().stream()
                .map(BrandDto::fromEntity)
                .toList();
    }

    @Transactional
    public BrandDto createBrand(BrandDto dto, String createdBy) {
        Brand entity = dto.toEntity();
        entity.setId(null);
        entity.setCreatedAt(LocalDateTime.now());
        entity.setCreatedBy(createdBy);
        return BrandDto.fromEntity(brandRepository.save(entity));
    }

    // ==================== Categories ====================

    @Transactional(readOnly = true)
    public List<ProductCategoryDto> getAllCategories() {
        return categoryRepository.findAll().stream()
                .map(ProductCategoryDto::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ProductCategoryDto> getRootCategories() {
        return categoryRepository.findByParentIsNullAndActiveTrue().stream()
                .map(ProductCategoryDto::fromEntityWithSubcategories)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProductCategoryDto getCategoryById(Long id) {
        return categoryRepository.findById(id)
                .map(ProductCategoryDto::fromEntityWithSubcategories)
                .orElseThrow(() -> new RuntimeException("Category not found: " + id));
    }

    @Transactional(readOnly = true)
    public List<ProductCategoryDto> getSubcategories(Long parentId) {
        return categoryRepository.findByParentId(parentId).stream()
                .map(ProductCategoryDto::fromEntity)
                .toList();
    }

    // ==================== Products ====================

    @Transactional(readOnly = true)
    public Page<ProductDto> getProducts(int page, int size, String query, Long categoryId, Boolean active, String sortBy, String sortDir) {
        Sort sort = Sort.by(Sort.Direction.fromString(sortDir), sortBy);
        Pageable pageable = PageRequest.of(page, size, sort);

        return inventoryProductRepository.findWithFilters(query, categoryId, active, pageable)
                .map(ProductDto::fromEntityWithVariants);
    }

    @Transactional(readOnly = true)
    public ProductDto getProductById(Long id) {
        return inventoryProductRepository.findById(id)
                .map(ProductDto::fromEntityWithVariants)
                .orElseThrow(() -> new RuntimeException("Product not found: " + id));
    }

    @Transactional
    public ProductDto createProduct(ProductDto dto, String createdBy) {
        InventoryProduct entity = InventoryProduct.builder()
                .name(dto.getName())
                .description(dto.getDescription())
                .brand(dto.getBrand())
                .tags(dto.getTags() != null ? String.join("|", dto.getTags()) : null)
                .active(dto.getActive() != null ? dto.getActive() : true)
                .createdAt(LocalDateTime.now())
                .createdBy(createdBy)
                .build();

        if (dto.getCategory() != null && dto.getCategory().getId() != null) {
            categoryRepository.findById(dto.getCategory().getId())
                    .ifPresent(entity::setCategory);
        }

        InventoryProduct saved = inventoryProductRepository.save(entity);
        return ProductDto.fromEntity(saved);
    }

    @Transactional
    public ProductDto updateProduct(Long id, ProductDto dto, String updatedBy) {
        InventoryProduct entity = inventoryProductRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found: " + id));

        entity.setName(dto.getName());
        entity.setDescription(dto.getDescription());
        entity.setBrand(dto.getBrand());
        entity.setTags(dto.getTags() != null ? String.join("|", dto.getTags()) : null);
        entity.setActive(dto.getActive());
        entity.setUpdatedAt(LocalDateTime.now());
        entity.setUpdatedBy(updatedBy);

        if (dto.getCategory() != null && dto.getCategory().getId() != null) {
            categoryRepository.findById(dto.getCategory().getId())
                    .ifPresent(entity::setCategory);
        }

        InventoryProduct saved = inventoryProductRepository.save(entity);
        return ProductDto.fromEntityWithVariants(saved);
    }

    @Transactional
    public void deleteProduct(Long id) {
        inventoryProductRepository.deleteById(id);
    }

    // ==================== Variants ====================

    @Transactional(readOnly = true)
    public List<ProductVariantDto> getVariantsByProductId(Long productId) {
        return variantRepository.findById(productId).stream()
                .map(ProductVariantDto::fromEntity)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProductVariantDto getVariantById(Long id) {
        return variantRepository.findById(id)
                .map(ProductVariantDto::fromEntity)
                .orElseThrow(() -> new RuntimeException("Variant not found: " + id));
    }

    @Transactional(readOnly = true)
    public List<ProductVariantDto> getLowStockVariants() {
        return variantRepository.findLowStockVariants().stream()
                .map(ProductVariantDto::fromEntity)
                .toList();
    }

    // ==================== Stock Movements ====================

    @Transactional
    public void adjustStock(Long variantId, Integer amount, String operationType, String notes, String createdBy) {
        InventoryProductVariant variant = variantRepository.findById(variantId)
                .orElseThrow(() -> new RuntimeException("Variant not found: " + variantId));

        // Update stock
        variant.setStock(variant.getStock() + amount);
        variant.setUpdatedAt(LocalDateTime.now());
        variant.setUpdatedBy(createdBy);
        variantRepository.save(variant);

        // Log movement
        StockMovementLog log = StockMovementLog.builder()
                .variant(variant)
                .amount(amount)
                .operationType(operationType)
                .notes(notes)
                .createdAt(LocalDateTime.now())
                .createdBy(createdBy)
                .build();
        stockMovementRepository.save(log);
    }

    @Transactional(readOnly = true)
    public Page<StockMovementDto> getStockMovements(Long variantId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return stockMovementRepository.findByVariantId(variantId, pageable)
                .map(StockMovementDto::fromEntity);
    }
}
