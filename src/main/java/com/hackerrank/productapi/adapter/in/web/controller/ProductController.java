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
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.Map;

@Slf4j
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
    private final DeleteAllProductsUseCase deleteAllProductUseCase;

    @Operation(
            summary = "Create a new product",
            description = "Registers a new product and returns its generated ID.",
            responses = {
                    @ApiResponse(responseCode = "201", description = "Product created successfully"),
                    @ApiResponse(responseCode = "400", description = "Invalid request body", content = @Content)
            }
    )
    @PostMapping(consumes = "application/json")
    public ResponseEntity<Map<String, String>> createProduct(@Valid @RequestBody CreateProductCmdDto bodyCmd) {
        String productCreatedId = createProductUseCase.createProduct(bodyCmd.toProductCommand());
        log.info("POST /products - creating product: {}", bodyCmd.getName());
        URI newProductUri = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(productCreatedId)
                .toUri();

        log.info("Product created successfully with id={}", productCreatedId);
        return ResponseEntity.created(newProductUri).body(Map.of("id", productCreatedId));
    }

    @Operation(
            summary = "List products with pagination",
            description = "Fetches a paginated list of products.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "List returned successfully")
            }
    )
    @GetMapping
    public ResponseEntity<PageResponse<ProductResponseDto>> getProducts(
            @Parameter(description = "Page number (starts from 1)") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "Number of products per page") @RequestParam(defaultValue = "10") int size
    ) {
        log.info("GET /products - paginating products: page={}, size={}", page, size);
        PaginatedResponse<Product> products = listProductUseCase.listProducts(page, size);
        PageResponse<ProductResponseDto> pageResponse = PageResponse.from(products, ProductResponseDto::from);

        log.info("Products returned successfully: {}", pageResponse);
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
        log.info("GET /products/{id} - fetching product: {}", id);
        Product product = detailProductUseCase.detailProduct(id);

        log.info("Product returned successfully: {}", product);
        return ResponseEntity.ok(ProductResponseDto.from(product));
    }

    @Operation(
            summary = "Update product attributes partially",
            description = "Partially updates a product using PATCH semantics.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Product updated successfully"),
                    @ApiResponse(responseCode = "400", description = "Invalid patch data")
            }
    )
    @PatchMapping(value = "/{id}")
    public ResponseEntity<ProductResponseDto> patchProduct(@PathVariable String id, @RequestBody PatchProductCmdDto bodyCmd) {
        Product updated = patchProductUseCase.patchProduct(id, bodyCmd.toProductCommand());
        log.info("PATCH /products/{id} - updating product: {} command: {}", id, bodyCmd);

        return ResponseEntity.ok(ProductResponseDto.from(updated));
    }

    @Operation(
            summary = "Delete a product by ID",
            description = "Deletes a product permanently.",
            responses = {
                    @ApiResponse(responseCode = "204", description = "Product deleted successfully"),
                    @ApiResponse(responseCode = "404", description = "Product not found")
            }
    )
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable String id) {
        log.info("DELETE /products/{id} - deleting product: {}", id);
        deleteProductUseCase.deleteProduct(id);
        log.info("Product deleted successfully: {}", id);
        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "Delete all products ",
            description = "Deletes all products persisted.",
            responses = {
                    @ApiResponse(responseCode = "204", description = "Product deleted successfully")
            }
    )
    @DeleteMapping("/erase")
    public ResponseEntity<Void> deleteAllProduct() {
        log.info("DELETE /products/erase - deleting all products");
        deleteAllProductUseCase.deleteAll();
        log.info("Products deleted successfully");
        return ResponseEntity.noContent().build();
    }

    @Operation(
            summary = "Compare multiple products",
            description = "Compares two or more products by attributes and specifications.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Comparison result returned successfully",
                            content = @Content(schema = @Schema(implementation = ProductComparisonResponse.class))),
                    @ApiResponse(responseCode = "400", description = "Invalid product IDs or insufficient products to compare")
            }
    )
    @GetMapping(value = "/compare")
    public ResponseEntity<ProductComparisonResponse> compareProducts(
            @Parameter(description = "List of product IDs to compare (at least 2 required)")
            @RequestParam() List<String> ids
    ) {
        log.info("GET /products/compare - comparing products: {}", ids);
        ProductComparisonResponse response = compareProductsUseCase.compareProducts(ids);
        log.info("Comparison result returned successfully: {}", response);
        return ResponseEntity.ok(response);
    }
}
