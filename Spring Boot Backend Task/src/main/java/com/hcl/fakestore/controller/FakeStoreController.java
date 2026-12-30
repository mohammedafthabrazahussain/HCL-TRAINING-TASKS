package com.hcl.fakestore.controller;

import com.hcl.fakestore.dto.FakeStoreProductDto;
import com.hcl.fakestore.service.FakeStoreService;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/fakestore")
@Validated
public class FakeStoreController {

    private final FakeStoreService fakeStoreService;

    public FakeStoreController(FakeStoreService fakeStoreService) {
        this.fakeStoreService = fakeStoreService;
    }

    @GetMapping("/products")
    public ResponseEntity<List<FakeStoreProductDto>> getAllProducts() {
        return ResponseEntity.ok(fakeStoreService.getAllProducts());
    }

    @GetMapping("/products/{id}")
    public ResponseEntity<FakeStoreProductDto> getProductById(
            @PathVariable @Positive(message = "Product id must be a positive number") Long id) {
        return ResponseEntity.ok(fakeStoreService.getProductById(id));
    }

    @GetMapping("/categories")
    public ResponseEntity<List<String>> getAllCategories() {
        return ResponseEntity.ok(fakeStoreService.getAllCategories());
    }

    @GetMapping("/products/category/{category}")
    public ResponseEntity<List<FakeStoreProductDto>> getProductsByCategory(
            @PathVariable @NotBlank(message = "Category must not be blank") String category) {
        return ResponseEntity.ok(fakeStoreService.getProductsByCategory(category));
    }
}
