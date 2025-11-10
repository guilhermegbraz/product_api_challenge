package com.hackerrank.productapi.adapter.out.persistence.csv.product;

import com.hackerrank.productapi.adapter.out.persistence.csv.CsvRepository;
import com.hackerrank.productapi.application.port.out.ProductRepository;
import com.hackerrank.productapi.domain.model.Product;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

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
    public boolean update(Product updated) {
        return super.update(updated.getId().toString(), updated);
    }

    @Override
    public boolean delete(UUID id) {
        return super.deleteById(id.toString());
    }

    @Override
    public List<Product> findByIds(List<UUID> list) {
        return super.findByIds(list.stream().map(Objects::toString).collect(Collectors.toSet()));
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
