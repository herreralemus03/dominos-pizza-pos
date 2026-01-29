package com.dominos.catalogs.controllers;

import com.dominos.catalogs.models.WeightUnitDto;
import com.dominos.catalogs.services.CatalogService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/catalogs")
public class CatalogController {

    private final CatalogService catalogService;

    public CatalogController(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    // ==================== Payment Methods ====================

    @GetMapping("/payment-methods")
    public ResponseEntity<?> getAllPaymentMethods() {
        return ResponseEntity.ok(catalogService.getAllPaymentMethods());
    }

    @GetMapping("/payment-methods/active")
    public ResponseEntity<?> getActivePaymentMethods() {
        return ResponseEntity.ok(catalogService.getActivePaymentMethods());
    }

    @GetMapping("/payment-methods/{id}")
    public ResponseEntity<?> getPaymentMethodById(@PathVariable Long id) {
        return ResponseEntity.ok(catalogService.getPaymentMethodById(id));
    }

    // ==================== Weekdays ====================

    @GetMapping("/weekdays")
    public ResponseEntity<?> getAllWeekdays() {
        return ResponseEntity.ok(catalogService.getAllWeekdays());
    }

    @GetMapping("/weekdays/active")
    public ResponseEntity<?> getActiveWeekdays() {
        return ResponseEntity.ok(catalogService.getActiveWeekdays());
    }

    @GetMapping("/weekdays/{id}")
    public ResponseEntity<?> getWeekdayById(@PathVariable Long id) {
        return ResponseEntity.ok(catalogService.getWeekdayById(id));
    }

    // ==================== Weight Units ====================

    @GetMapping("/weight-units")
    public ResponseEntity<?> getAllWeightUnits() {
        return ResponseEntity.ok(catalogService.getAllWeightUnits());
    }

    @GetMapping("/weight-units/active")
    public ResponseEntity<?> getActiveWeightUnits() {
        return ResponseEntity.ok(catalogService.getActiveWeightUnits());
    }

    @GetMapping("/weight-units/{id}")
    public ResponseEntity<?> getWeightUnitById(@PathVariable Long id) {
        return ResponseEntity.ok(catalogService.getWeightUnitById(id));
    }

    @PostMapping("/weight-units")
    public ResponseEntity<?> createWeightUnit(
            @RequestBody WeightUnitDto dto,
            @RequestHeader(value = "X-User", defaultValue = "system") String user
    ) {
        return ResponseEntity.ok(catalogService.createWeightUnit(dto, user));
    }

    @PutMapping("/weight-units/{id}")
    public ResponseEntity<?> updateWeightUnit(
            @PathVariable Long id,
            @RequestBody WeightUnitDto dto,
            @RequestHeader(value = "X-User", defaultValue = "system") String user
    ) {
        return ResponseEntity.ok(catalogService.updateWeightUnit(id, dto, user));
    }

    @DeleteMapping("/weight-units/{id}")
    public ResponseEntity<?> deleteWeightUnit(@PathVariable Long id) {
        catalogService.deleteWeightUnit(id);
        return ResponseEntity.ok().build();
    }
}
