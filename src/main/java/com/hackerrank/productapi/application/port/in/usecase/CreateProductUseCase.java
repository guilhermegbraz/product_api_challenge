package com.hackerrank.productapi.application.port.in.usecase;

import com.hackerrank.productapi.application.port.in.model.CreateProductCommand;

public interface CreateProductUseCase {
    String createProduct(CreateProductCommand command);
}
