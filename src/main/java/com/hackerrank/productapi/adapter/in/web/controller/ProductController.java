package com.hackerrank.productapi.adapter.in.web.controller;

import com.hackerrank.productapi.adapter.in.web.dto.CreateProductCmdDto;
import com.hackerrank.productapi.adapter.in.web.dto.PageResponse;
import com.hackerrank.productapi.application.port.in.model.PaginatedResponse;
import com.hackerrank.productapi.application.port.in.usecase.CreateProductUseCase;
import com.hackerrank.productapi.application.port.in.usecase.ListProductUseCase;
import com.hackerrank.productapi.domain.model.Product;
import jakarta.validation.Valid;
import org.springframework.data.repository.query.Param;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.Map;

@RestController
@RequestMapping("/products")
public class ProductController {
    private final CreateProductUseCase createProductUseCase;
    private final ListProductUseCase listProductUseCase;

    public ProductController(CreateProductUseCase createProductUseCase, ListProductUseCase listProductUseCase) {
        this.createProductUseCase = createProductUseCase;
        this.listProductUseCase = listProductUseCase;
    }

    @PostMapping(consumes = "application/json")
    public ResponseEntity<Map<String, String>> createProduct(@Valid @RequestBody CreateProductCmdDto bodyCmd) {
        String productCreatedId = createProductUseCase.createProduct(bodyCmd.toProductCommand());
        URI newProductUri = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(productCreatedId)
                .toUri();

        return ResponseEntity.created(newProductUri).body(Map.of("id", productCreatedId));
    }

    @GetMapping
    public ResponseEntity<PageResponse<Product>> getProducts(
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        PaginatedResponse<Product> products = listProductUseCase.listProducts(page, size);
        PageResponse<Product> pageResponse = PageResponse.from(products);

        return ResponseEntity.ok(pageResponse);
    }
}
