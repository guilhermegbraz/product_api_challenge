package com.hackerrank.productapi.application.port.in.usecase;

import com.hackerrank.productapi.domain.model.Product;

public interface DetailProductUseCase {
    Product detailProduct(String id);
}
