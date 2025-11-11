package com.hackerrank.productapi.application.port.out;

import com.hackerrank.productapi.domain.model.Product;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProductRepository {
    UUID save(Product product);
    long count();
    List<Product> listProducts(int offset, int size);
    Optional<Product> findById(UUID id);
    boolean update(Product updated);
    boolean delete(UUID id);
    void deleteAll();
    List<Product> findByIds(List<UUID> list);
}
