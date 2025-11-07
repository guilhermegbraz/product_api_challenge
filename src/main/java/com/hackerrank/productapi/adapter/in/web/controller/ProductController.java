package com.hackerrank.productapi.adapter.in.web.controller;

import com.hackerrank.productapi.adapter.in.web.dto.CreateProductCmdDto;
import com.hackerrank.productapi.application.port.in.CreateProductUseCase;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/products")
public class ProductController {
    private final CreateProductUseCase createProductUseCase;

    public ProductController(CreateProductUseCase createProductUseCase) {
        this.createProductUseCase = createProductUseCase;
    }

    @PostMapping
    public ResponseEntity<Map<String, String>> createProduct(@Valid @RequestBody CreateProductCmdDto bodyCmd) {
        String productCreatedId = createProductUseCase.createProduct(bodyCmd.toProductCommand());
        return ResponseEntity.ok(Map.of("productId", productCreatedId));
    }
}
