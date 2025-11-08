package com.hackerrank.productapi.adapter.out.persistence.csv.product;

import com.hackerrank.productapi.adapter.out.persistence.csv.CsvRepository;
import com.hackerrank.productapi.application.port.out.ProductRepository;
import com.hackerrank.productapi.domain.model.Product;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class CsvProductRepository extends CsvRepository<Product> implements ProductRepository {

    private static final String DEFAULT_CSV_FILE_PATH = "csv-db/products.csv";

    public CsvProductRepository() {
        this(DEFAULT_CSV_FILE_PATH);
    }

    public CsvProductRepository(String path) {
        super(Product.class, path);
    }

    public UUID save(Product product) {
        return super.persist(product).getId();
    }

    @Override
    public long count() {
        return super.countRecords();
    }

    @Override
    public List<Product> listProducts(int offset, int size) {
        return super.findAll(offset, size);
    }

    @Override
    public Optional<Product> findById(UUID id) {
        return super.findById(id.toString());
    }

    @Override
    public Product update(Product updated) {
        boolean productUpdatedSuccess = super.update(updated.getId().toString(), updated);
        if (productUpdatedSuccess) {
            return updated;
        } else {
            throw new RuntimeException("Unable to update product.");
        }
    }

    @Override
    public Product deserialize(String line, String[] headers) {
        return ProductCsvMapper.deserialize(line);
    }

    @Override
    public String serialize(Product entity) {
        return ProductCsvMapper.serialize(entity);
    }
}
