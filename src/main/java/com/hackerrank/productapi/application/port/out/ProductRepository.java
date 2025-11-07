package com.hackerrank.productapi.application.port.out;

import com.hackerrank.productapi.domain.model.Product;

import java.util.UUID;

public interface ProductRepository {
    UUID save(Product product);
}
