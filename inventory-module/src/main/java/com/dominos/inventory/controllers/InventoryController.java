package com.dominos.inventory.controllers;

import com.dominos.inventory.models.BrandDto;
import com.dominos.inventory.models.ProductDto;
import com.dominos.inventory.services.InventoryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    // ==================== Brands ====================

    @GetMapping("/brands")
    public ResponseEntity<?> getAllBrands() {
        return ResponseEntity.ok(inventoryService.getAllBrands());
    }

    @GetMapping("/brands/active")
    public ResponseEntity<?> getActiveBrands() {
        return ResponseEntity.ok(inventoryService.getActiveBrands());
    }

    @PostMapping("/brands")
    public ResponseEntity<?> createBrand(
            @RequestBody BrandDto dto,
            @RequestHeader(value = "X-User", defaultValue = "system") String user
    ) {
        return ResponseEntity.ok(inventoryService.createBrand(dto, user));
    }

    // ==================== Categories ====================

    @GetMapping("/categories")
    public ResponseEntity<?> getAllCategories() {
        return ResponseEntity.ok(inventoryService.getAllCategories());
    }

    @GetMapping("/categories/root")
    public ResponseEntity<?> getRootCategories() {
        return ResponseEntity.ok(inventoryService.getRootCategories());
    }

    @GetMapping("/categories/{id}")
    public ResponseEntity<?> getCategoryById(@PathVariable Long id) {
        return ResponseEntity.ok(inventoryService.getCategoryById(id));
    }

    @GetMapping("/categories/{id}/subcategories")
    public ResponseEntity<?> getSubcategories(@PathVariable Long id) {
        return ResponseEntity.ok(inventoryService.getSubcategories(id));
    }

    // ==================== Products ====================

    @GetMapping("/products")
    public ResponseEntity<?> getProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String query,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Boolean active,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir
    ) {
        return ResponseEntity.ok(inventoryService.getProducts(page, size, query, categoryId, active, sortBy, sortDir));
    }

    @GetMapping("/products/{id}")
    public ResponseEntity<?> getProductById(@PathVariable Long id) {
        return ResponseEntity.ok(inventoryService.getProductById(id));
    }

    @PostMapping("/products")
    public ResponseEntity<?> createProduct(
            @RequestBody ProductDto dto,
            @RequestHeader(value = "X-User", defaultValue = "system") String user
    ) {
        return ResponseEntity.ok(inventoryService.createProduct(dto, user));
    }

    @PutMapping("/products/{id}")
    public ResponseEntity<?> updateProduct(
            @PathVariable Long id,
            @RequestBody ProductDto dto,
            @RequestHeader(value = "X-User", defaultValue = "system") String user
    ) {
        return ResponseEntity.ok(inventoryService.updateProduct(id, dto, user));
    }

    @DeleteMapping("/products/{id}")
    public ResponseEntity<?> deleteProduct(@PathVariable Long id) {
        inventoryService.deleteProduct(id);
        return ResponseEntity.ok().build();
    }

    // ==================== Variants ====================

    @GetMapping("/products/{productId}/variants")
    public ResponseEntity<?> getVariantsByProductId(@PathVariable Long productId) {
        return ResponseEntity.ok(inventoryService.getVariantsByProductId(productId));
    }

    @GetMapping("/variants/{id}")
    public ResponseEntity<?> getVariantById(@PathVariable Long id) {
        return ResponseEntity.ok(inventoryService.getVariantById(id));
    }

    @GetMapping("/variants/low-stock")
    public ResponseEntity<?> getLowStockVariants() {
        return ResponseEntity.ok(inventoryService.getLowStockVariants());
    }

    // ==================== Stock ====================

    @PostMapping("/variants/{id}/stock")
    public ResponseEntity<?> adjustStock(
            @PathVariable Long id,
            @RequestBody Map<String, Object> request,
            @RequestHeader(value = "X-User", defaultValue = "system") String user
    ) {
        Integer amount = (Integer) request.get("amount");
        String operationType = (String) request.get("operationType");
        String notes = (String) request.get("notes");

        inventoryService.adjustStock(id, amount, operationType, notes, user);
        return ResponseEntity.ok(Map.of("message", "Stock adjusted successfully"));
    }

    @GetMapping("/variants/{id}/stock-movements")
    public ResponseEntity<?> getStockMovements(
            @PathVariable Long id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        return ResponseEntity.ok(inventoryService.getStockMovements(id, page, size));
    }
}
