package com.hackerrank.productapi.adapter.in.web;

import com.hackerrank.productapi.application.port.in.CreateProductCommand;
import com.hackerrank.productapi.application.port.in.CreateProductUseCase;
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
    public ResponseEntity<Map<String, String>> createProduct(@RequestBody CreateProductCommand requestBody) {
        String productCreatedId = createProductUseCase.createProduct(requestBody);
        return ResponseEntity.ok(Map.of("productId", productCreatedId));
    }
}
