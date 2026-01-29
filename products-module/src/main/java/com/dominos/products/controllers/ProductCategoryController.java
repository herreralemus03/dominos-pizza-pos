package com.dominos.products.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.dominos.inventory.models.ProductCategoryDto;
import com.dominos.products.services.ProductCategoryService;

@RestController
@RequestMapping("/api/categories")
public class ProductCategoryController {

    private final ProductCategoryService productCategoryService;

    public ProductCategoryController(ProductCategoryService productCategoryService) {
        this.productCategoryService = productCategoryService;
    }

    @GetMapping
    public ResponseEntity<?> getAllCategories() {
        return ResponseEntity.ok(productCategoryService.findAll());
    }

    @GetMapping("/active")
    public ResponseEntity<?> getAllActiveCategories() {
        return ResponseEntity.ok(productCategoryService.findAllActive());
    }

    @GetMapping("/root")
    public ResponseEntity<?> getRootCategories() {
        return ResponseEntity.ok(productCategoryService.findRootCategories());
    }

    @GetMapping("/{id}/subcategories")
    public ResponseEntity<?> getSubcategories(@PathVariable("id") Long id) {
        return ResponseEntity.ok(productCategoryService.findSubcategories(id));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getCategoryById(@PathVariable("id") Long id) {
        return ResponseEntity.ok(productCategoryService.findById(id));
    }

    @PostMapping
    public ResponseEntity<?> createCategory(@RequestBody ProductCategoryDto category) {
        return ResponseEntity.ok(productCategoryService.create(category));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateCategory(
            @PathVariable("id") Long id,
            @RequestBody ProductCategoryDto category
    ) {
        return ResponseEntity.ok(productCategoryService.update(id, category));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteCategory(@PathVariable("id") Long id) {
        productCategoryService.delete(id);
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<?> changeStatus(
            @PathVariable("id") Long id,
            @RequestParam(name = "active") Boolean active
    ) {
        return ResponseEntity.ok(productCategoryService.changeStatus(id, active));
    }
}
