package com.hackerrank.productapi.application.port.in.usecase;

import com.hackerrank.productapi.application.port.in.model.PaginatedResponse;
import com.hackerrank.productapi.domain.model.Product;

public interface ListProductUseCase {
    PaginatedResponse<Product> listProducts(int page, int size);
}
