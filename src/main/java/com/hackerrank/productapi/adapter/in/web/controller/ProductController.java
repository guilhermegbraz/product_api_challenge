package com.hackerrank.productapi.adapter.in.web.controller;

import com.hackerrank.productapi.adapter.in.web.dto.CreateProductCmdDto;
import com.hackerrank.productapi.adapter.in.web.dto.PageResponse;
import com.hackerrank.productapi.adapter.in.web.dto.PatchProductCmdDto;
import com.hackerrank.productapi.adapter.in.web.dto.ProductResponseDto;
import com.hackerrank.productapi.application.port.in.model.PaginatedResponse;
import com.hackerrank.productapi.application.port.in.model.ProductComparisonResponse;
import com.hackerrank.productapi.application.port.in.usecase.*;
import com.hackerrank.productapi.domain.model.Product;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/products")
@AllArgsConstructor
@Tag(name = "Products", description = "Endpoints for product management and comparison")
public class ProductController {
    private final CreateProductUseCase createProductUseCase;
    private final ListProductUseCase listProductUseCase;
    private final DetailProductUseCase detailProductUseCase;
    private final PatchProductUseCase patchProductUseCase;
    private final DeleteProductUseCase deleteProductUseCase;
    private final CompareProductsUseCase compareProductsUseCase;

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
    public ResponseEntity<PageResponse<ProductResponseDto>> getProducts(
            @Parameter(description = "Page number (starts from 1)") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "Number of products per page") @RequestParam(defaultValue = "10") int size
    ) {
        PaginatedResponse<Product> products = listProductUseCase.listProducts(page, size);
        PageResponse<ProductResponseDto> pageResponse = PageResponse.from(products, ProductResponseDto::from);

        return ResponseEntity.ok(pageResponse);
    }

    @Operation(
            summary = "Get product details by ID",
            description = "Fetches detailed information about a specific product.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Product found successfully"),
                    @ApiResponse(responseCode = "404", description = "Product not found")
            }
    )
    @GetMapping(value = "/{id}")
    public ResponseEntity<ProductResponseDto> getProduct(@PathVariable String id) {
        Product product = detailProductUseCase.detailProduct(id);

        return ResponseEntity.ok(ProductResponseDto.from(product));
    }

    @PatchMapping(value = "/{id}")
    public ResponseEntity<ProductResponseDto> patchProduct(@PathVariable String id, @RequestBody PatchProductCmdDto bodyCmd) {
        Product updated = patchProductUseCase.patchProduct(id, bodyCmd.toProductCommand());
        return ResponseEntity.ok(ProductResponseDto.from(updated));
    }

    @DeleteMapping(value = "/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable String id) {
        deleteProductUseCase.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping(value = "/compare")
    public ResponseEntity<ProductComparisonResponse> compareProducts(
            @Parameter(description = "List of product IDs to compare (at least 2 required)")
            @RequestParam(required = true) List<String> ids
    ) {
        return ResponseEntity.ok(compareProductsUseCase.compareProducts(ids));
    }
}
