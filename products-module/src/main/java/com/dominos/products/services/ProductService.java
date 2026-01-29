package com.dominos.products.services;

import com.dominos.products.entities.*;
import com.dominos.products.models.*;
import com.dominos.products.repositories.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final SellingProductRepository sellingProductRepository;
    private final SellingProductOptionRepository sellingProductOptionRepository;
    private final PromotionRepository promotionRepository;
    private final PromotionProductRepository promotionProductRepository;

    // Selling Product methods
    @Transactional
    public SellingProductDto createSellingProduct(SellingProductDto dto) {
        SellingProduct product = SellingProduct.builder()
                .name(dto.getName())
                .description(dto.getDescription())
                .category(dto.getCategory())
                .basePrice(dto.getBasePrice())
                .sellingPrice(dto.getSellingPrice())
                .costPrice(dto.getCostPrice())
                .taxRate(dto.getTaxRate())
                .isTaxable(dto.getIsTaxable())
                .imageSrc(dto.getImageUrl())
                .active(dto.getIsActive() != null ? dto.getIsActive() : true)
                .isFeatured(dto.getIsFeatured() != null ? dto.getIsFeatured() : false)
                .stockQuantity(dto.getStockQuantity() != null ? dto.getStockQuantity() : 0)
                .minStockLevel(dto.getMinStockLevel())
                .maxStockLevel(dto.getMaxStockLevel())
                .reorderPoint(dto.getReorderPoint())
                .tags(dto.getTags())
                .createdAt(LocalDateTime.now())
                .build();

        product = sellingProductRepository.save(product);
        return mapToDto(product);
    }

    @Transactional(readOnly = true)
    public SellingProductDto getProductById(Long id) {
        SellingProduct product = sellingProductRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        return mapToDto(product);
    }

    @Transactional(readOnly = true)
    public List<SellingProductDto> getAllProducts() {
        return sellingProductRepository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<SellingProductDto> getActiveProducts() {
        return sellingProductRepository.findByActiveTrue().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<SellingProductDto> searchProducts(String keyword) {
        return sellingProductRepository.searchProducts(keyword).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Transactional
    public SellingProductDto updateProduct(Long id, SellingProductDto dto) {
        SellingProduct product = sellingProductRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        product.setName(dto.getName());
        product.setDescription(dto.getDescription());
        product.setCategory(dto.getCategory());
        product.setBasePrice(dto.getBasePrice());
        product.setSellingPrice(dto.getSellingPrice());
        product.setCostPrice(dto.getCostPrice());
        product.setTaxRate(dto.getTaxRate());
        product.setIsTaxable(dto.getIsTaxable());
        product.setImageSrc(dto.getImageUrl());
        product.setActive(dto.getIsActive());
        product.setIsFeatured(dto.getIsFeatured());
        product.setUpdatedAt(LocalDateTime.now());

        product = sellingProductRepository.save(product);
        return mapToDto(product);
    }

    // Methods for compatibility with ProductController
    @Transactional(readOnly = true)
    public Page<SellingProductDto> findAll(
            Integer page,
            Integer size,
            String searchQuery,
            Long categoryId,
            String[] creationDate,
            Boolean active,
            Sort sort
    ) {
        List<SellingProduct> products = sellingProductRepository.findAll();

        // Apply filters
        if (searchQuery != null && !searchQuery.trim().isEmpty()) {
            products = products.stream()
                    .filter(p -> p.getName().toLowerCase().contains(searchQuery.toLowerCase()) ||
                            (p.getDescription() != null && p.getDescription().toLowerCase().contains(searchQuery.toLowerCase())) ||
                            (p.getTags() != null && p.getTags().toLowerCase().contains(searchQuery.toLowerCase())))
                    .collect(Collectors.toList());
        }

        if (categoryId != null) {
            products = products.stream()
                    .filter(p -> p.getCategory() != null && p.getCategory().equals(categoryId.toString()))
                    .collect(Collectors.toList());
        }

        if (active != null) {
            products = products.stream()
                    .filter(p -> p.getActive() != null && p.getActive().equals(active))
                    .collect(Collectors.toList());
        }

        List<SellingProductDto> dtos = products.stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());

        // Manual pagination
        int start = page * size;
        int end = Math.min(start + size, dtos.size());

        if (start > dtos.size()) {
            return new PageImpl<>(List.of(), PageRequest.of(page, size, sort), dtos.size());
        }

        return new PageImpl<>(dtos.subList(start, end), PageRequest.of(page, size, sort), dtos.size());
    }

    @Transactional(readOnly = true)
    public Page<SellingProductDto> findAllActive(Integer page, Integer size, Sort sort) {
        List<SellingProductDto> products = sellingProductRepository.findByActiveTrue().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());

        int start = page * size;
        int end = Math.min(start + size, products.size());

        if (start > products.size()) {
            return new PageImpl<>(List.of(), PageRequest.of(page, size, sort), products.size());
        }

        return new PageImpl<>(products.subList(start, end), PageRequest.of(page, size, sort), products.size());
    }

    @Transactional(readOnly = true)
    public SellingProductDto findById(Long id) {
        return getProductById(id);
    }

    @Transactional
    public SellingProductDto create(SellingProductDto dto) {
        return createSellingProduct(dto);
    }

    @Transactional
    public SellingProductDto update(Long id, SellingProductDto dto) {
        return updateProduct(id, dto);
    }

    @Transactional
    public void delete(Long id) {
        SellingProduct product = sellingProductRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + id));
        sellingProductRepository.delete(product);
    }

    @Transactional
    public void deleteByIds(List<Long> ids) {
        List<SellingProduct> products = sellingProductRepository.findAllById(ids);
        sellingProductRepository.deleteAll(products);
    }

    @Transactional
    public SellingProductDto changeStatus(Long id, Boolean active) {
        SellingProduct product = sellingProductRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + id));
        product.setActive(active);
        product.setUpdatedAt(LocalDateTime.now());
        product = sellingProductRepository.save(product);
        return mapToDto(product);
    }

    // Promotion methods
    @Transactional
    public PromotionDto createPromotion(PromotionDto dto) {
        Promotion promotion = Promotion.builder()
                .name(dto.getName())
                .description(dto.getDescription())
                .promoCode(dto.getPromoCode())
                .discountType(dto.getDiscountType())
                .discountValue(dto.getDiscountValue())
                .maxDiscountAmount(dto.getMaxDiscountAmount())
                .minPurchaseAmount(dto.getMinPurchaseAmount())
                .startDate(dto.getStartDate())
                .endDate(dto.getEndDate())
                .usageLimit(dto.getUsageLimit())
                .usageCount(0)
                .perUserLimit(dto.getPerUserLimit())
                .isActive(dto.getIsActive() != null ? dto.getIsActive() : true)
                .isStackable(dto.getIsStackable())
                .priority(dto.getPriority())
                .appliesTo(dto.getAppliesTo())
                .customerEligibility(dto.getCustomerEligibility())
                .termsConditions(dto.getTermsConditions())
                .createdAt(LocalDateTime.now())
                .build();

        promotion = promotionRepository.save(promotion);
        return mapPromotionToDto(promotion);
    }

    @Transactional(readOnly = true)
    public List<PromotionDto> getActivePromotions() {
        return promotionRepository.findActivePromotions(LocalDateTime.now()).stream()
                .map(this::mapPromotionToDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public PromotionDto validatePromoCode(String promoCode) {
        Promotion promotion = promotionRepository.findValidPromoCode(promoCode, LocalDateTime.now())
                .orElseThrow(() -> new RuntimeException("Invalid or expired promo code"));
        return mapPromotionToDto(promotion);
    }

    @Transactional
    public void incrementPromotionUsage(Long promotionId) {
        Promotion promotion = promotionRepository.findById(promotionId)
                .orElseThrow(() -> new RuntimeException("Promotion not found"));
        promotion.setUsageCount(promotion.getUsageCount() + 1);
        promotionRepository.save(promotion);
    }

    // Mapping methods
    private SellingProductDto mapToDto(SellingProduct product) {
        List<SellingProductOptionDto> options = sellingProductOptionRepository
                .findBySellingProductIdAndActiveTrue(product.getId())
                .stream()
                .map(this::mapOptionToDto)
                .collect(Collectors.toList());

        return SellingProductDto.builder()
                .id(product.getId())
                .name(product.getName())
                .description(product.getDescription())
                .category(product.getCategory())
                .basePrice(product.getBasePrice())
                .sellingPrice(product.getSellingPrice())
                .costPrice(product.getCostPrice())
                .taxRate(product.getTaxRate())
                .isTaxable(product.getIsTaxable())
                .imageUrl(product.getImageSrc())
                .isActive(product.getActive())
                .isFeatured(product.getIsFeatured())
                .stockQuantity(product.getStockQuantity())
                .minStockLevel(product.getMinStockLevel())
                .maxStockLevel(product.getMaxStockLevel())
                .reorderPoint(product.getReorderPoint())
                .tags(product.getTags())
                .createdAt(product.getCreatedAt())
                .updatedAt(product.getUpdatedAt())
                .options(options)
                .build();
    }

    private SellingProductOptionDto mapOptionToDto(SellingProductOption option) {
        return SellingProductOptionDto.builder()
                .id(option.getId())
                .sellingProductId(option.getSellingProduct().getId())
                .optionGroup(option.getOptionGroup())
                .optionName(option.getOptionName())
                .additionalPrice(option.getAdditionalPrice())
                .isDefault(option.getIsDefault())
                .active(option.getActive())
                .displayOrder(option.getDisplayOrder())
                .build();
    }

    private PromotionDto mapPromotionToDto(Promotion promotion) {
        return PromotionDto.builder()
                .id(promotion.getId())
                .name(promotion.getName())
                .description(promotion.getDescription())
                .promoCode(promotion.getPromoCode())
                .discountType(promotion.getDiscountType())
                .discountValue(promotion.getDiscountValue())
                .maxDiscountAmount(promotion.getMaxDiscountAmount())
                .minPurchaseAmount(promotion.getMinPurchaseAmount())
                .startDate(promotion.getStartDate())
                .endDate(promotion.getEndDate())
                .usageLimit(promotion.getUsageLimit())
                .usageCount(promotion.getUsageCount())
                .perUserLimit(promotion.getPerUserLimit())
                .isActive(promotion.getIsActive())
                .isStackable(promotion.getIsStackable())
                .priority(promotion.getPriority())
                .appliesTo(promotion.getAppliesTo())
                .customerEligibility(promotion.getCustomerEligibility())
                .termsConditions(promotion.getTermsConditions())
                .createdAt(promotion.getCreatedAt())
                .updatedAt(promotion.getUpdatedAt())
                .build();
    }

}
