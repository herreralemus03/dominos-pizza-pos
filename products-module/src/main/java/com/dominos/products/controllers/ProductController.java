package com.dominos.products.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.dominos.products.models.SellingProductDto;
import com.dominos.products.services.ProductService;
import com.dominos.products.utils.AppUtils;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public ResponseEntity<?> getAllProducts(
            @RequestParam(name = "page", defaultValue = "0") Integer page,
            @RequestParam(name = "size", defaultValue = "10") Integer size,
            @RequestParam(name = "search", defaultValue = "") String searchQuery,
            @RequestParam(name = "category_id", required = false) Long categoryId,
            @RequestParam(name = "created_between", required = false) String[] creationDate,
            @RequestParam(name = "active", required = false) Boolean active,
            @RequestParam(name = "sort", defaultValue = "id,asc") String[] sort
    ) {
        return ResponseEntity.ok(
                productService.findAll(
                        page,
                        size,
                        searchQuery,
                        categoryId,
                        creationDate,
                        active,
                        AppUtils.parseSort(sort)
                )
        );
    }

    @GetMapping("/active")
    public ResponseEntity<?> getAllActiveProducts(
            @RequestParam(name = "page", defaultValue = "0") Integer page,
            @RequestParam(name = "size", defaultValue = "10") Integer size,
            @RequestParam(name = "sort", defaultValue = "id,asc") String[] sort
    ) {
        return ResponseEntity.ok(
                productService.findAllActive(page, size, AppUtils.parseSort(sort))
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getProductById(@PathVariable("id") Long id) {
        return ResponseEntity.ok(productService.findById(id));
    }

    @PostMapping
    public ResponseEntity<?> createProduct(@RequestBody SellingProductDto product) {
        return ResponseEntity.ok(productService.create(product));
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateProduct(
            @PathVariable("id") Long id,
            @RequestBody SellingProductDto product
    ) {
        return ResponseEntity.ok(productService.update(id, product));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteProduct(@PathVariable("id") Long id) {
        productService.delete(id);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping
    public ResponseEntity<?> deleteProducts(@RequestParam("ids") List<Long> ids) {
        productService.deleteByIds(ids);
        return ResponseEntity.ok().build();
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<?> changeStatus(
            @PathVariable("id") Long id,
            @RequestParam(name = "active") Boolean active
    ) {
        return ResponseEntity.ok(productService.changeStatus(id, active));
    }
}
