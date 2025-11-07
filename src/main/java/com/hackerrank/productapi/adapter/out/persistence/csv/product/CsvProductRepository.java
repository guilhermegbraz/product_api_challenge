package com.hackerrank.productapi.adapter.out.persistence.csv.product;

import com.hackerrank.productapi.adapter.out.persistence.csv.CsvRepository;
import com.hackerrank.productapi.application.port.out.ProductRepository;
import com.hackerrank.productapi.domain.model.Product;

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
    public Product deserialize(String line, String[] headers) {
        return ProductCsvMapper.deserialize(line);
    }

    @Override
    public String serialize(Product entity) {
        return ProductCsvMapper.serialize(entity);
    }
}
