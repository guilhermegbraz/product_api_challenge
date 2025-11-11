package com.hackerrank.productapi.application.service;

import com.hackerrank.productapi.application.port.in.usecase.DeleteAllProductsUseCase;
import com.hackerrank.productapi.application.port.out.ProductRepository;

public class DeleteAllProductsUseCaseImpl implements DeleteAllProductsUseCase {

    private final ProductRepository productRepository;

    public DeleteAllProductsUseCaseImpl(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    public void deleteAll() {
        productRepository.deleteAll();
    }
}
