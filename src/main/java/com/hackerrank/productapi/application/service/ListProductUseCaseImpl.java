package com.hackerrank.productapi.application.service;

import com.hackerrank.productapi.application.port.in.model.PaginatedResponse;
import com.hackerrank.productapi.application.port.in.usecase.ListProductUseCase;
import com.hackerrank.productapi.application.port.out.ProductRepository;
import com.hackerrank.productapi.domain.model.Product;

import java.util.List;

public class ListProductUseCaseImpl implements ListProductUseCase {

    private final ProductRepository productRepository;

    public ListProductUseCaseImpl(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    public PaginatedResponse<Product> listProducts(int page, int size) {
        List<Product> products = productRepository.listProducts(page, size);
        long totalElements = productRepository.count();

        return PaginatedResponse.<Product>builder()
                .data(products)
                .page(page)
                .size(products.size())
                .limit(size)
                .totalCount(totalElements)
                .build();
    }
}
