package com.hackerrank.productapi.application.service;

import com.hackerrank.productapi.adapter.out.persistence.exception.PersistenceException;
import com.hackerrank.productapi.application.port.in.exception.ApplicationException;
import com.hackerrank.productapi.application.port.in.exception.ExceptionType;
import com.hackerrank.productapi.application.port.in.model.PaginatedResponse;
import com.hackerrank.productapi.application.port.in.usecase.ListProductUseCase;
import com.hackerrank.productapi.application.port.out.ProductRepository;
import com.hackerrank.productapi.domain.model.Product;

import java.util.List;

import static com.hackerrank.productapi.application.port.in.exception.ApplicationExceptionCode.LIST_PRODUCTS_ERROR;

public class ListProductUseCaseImpl implements ListProductUseCase {

    private final ProductRepository productRepository;

    public ListProductUseCaseImpl(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    public PaginatedResponse<Product> listProducts(int page, int size) {
        try {
            int offset = (page - 1) * size;
            List<Product> products = productRepository.listProducts(offset, size);
            long totalElements = productRepository.count();

            return PaginatedResponse.<Product>builder()
                    .data(products)
                    .page(page)
                    .size(products.size())
                    .limit(size)
                    .totalCount(totalElements)
                    .build();
        } catch (PersistenceException e) {
            throw new ApplicationException(LIST_PRODUCTS_ERROR, List.of(e), ExceptionType.APPLICATION);
        }
    }
}
