package com.hackerrank.productapi.adapter.out.persistence.csv.product;

import com.hackerrank.productapi.adapter.out.persistence.csv.CsvRepository;
import com.hackerrank.productapi.application.port.out.ProductRepository;
import com.hackerrank.productapi.domain.model.Product;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * CSV-based implementation of {@link ProductRepository}.
 * <p>
 * This class provides basic CRUD operations for {@link Product} entities,
 * backed by a flat CSV file. It is mainly intended for lightweight use cases
 * or testing environments where a relational database is not required.
 * </p>
 *
 * <p>
 * Each record in the CSV file is serialized/deserialized through
 * {@link ProductCsvMapper}.
 * </p>
 *
 * <p>
 * This repository is not thread-safe and should not be used concurrently
 * by multiple threads unless external synchronization is provided.
 * </p>
 */
@Slf4j
public class CsvProductRepository extends CsvRepository<Product> implements ProductRepository {

    /**
     * Creates a new {@code CsvProductRepository} for managing product data
     * stored in a CSV file.
     *
     * @param csvFilePath path to the CSV file used for persistence.
     */
    public CsvProductRepository(String csvFilePath) {
        super(Product.class, csvFilePath);
        log.info("Initialized CsvProductRepository with file path: {}", csvFilePath);
    }

    /**
     * Persists a new product to the CSV file.
     *
     * @param product the {@link Product} to save.
     * @return the unique identifier of the saved product.
     */
    @Override
    public UUID save(Product product) {
        log.debug("Saving product to CSV: {}", product);
        UUID id = super.persist(product).getId();
        log.info("Product {} successfully saved to CSV", id);
        return id;
    }

    /**
     * Counts the total number of products stored in the CSV file.
     *
     * @return the total number of products.
     */
    @Override
    public long count() {
        long total = super.countRecords();
        log.debug("Total product records found in CSV: {}", total);
        return total;
    }

    /**
     * Retrieves a paginated list of products from the CSV file.
     *
     * @param offset starting index of the records.
     * @param size   maximum number of records to retrieve.
     * @return a list of products within the specified range.
     */
    @Override
    public List<Product> listProducts(int offset, int size) {
        log.debug("Listing products from CSV [offset={}, size={}]", offset, size);
        List<Product> products = super.findAll(offset, size);
        log.info("Fetched {} products from CSV", products.size());
        return products;
    }

    /**
     * Finds a product by its unique identifier.
     *
     * @param id the product ID.
     * @return an {@link Optional} containing the product if found.
     */
    @Override
    public Optional<Product> findById(UUID id) {
        log.debug("Searching for product with ID {} in CSV", id);
        Optional<Product> result = super.findById(id.toString());
        if (result.isPresent()) {
            log.debug("Product {} found in CSV", id);
        } else {
            log.warn("Product {} not found in CSV", id);
        }
        return result;
    }

    /**
     * Updates an existing product record in the CSV file.
     *
     * @param updated the updated {@link Product}.
     * @return {@code true} if the update was successful; otherwise {@code false}.
     */
    @Override
    public boolean update(Product updated) {
        log.debug("Updating product {} in CSV", updated.getId());
        boolean success = super.update(updated.getId().toString(), updated);
        if (success) {
            log.info("Product {} successfully updated in CSV", updated.getId());
        } else {
            log.warn("Failed to update product {} — record not found", updated.getId());
        }
        return success;
    }

    /**
     * Deletes a product record from the CSV file by ID.
     *
     * @param id the product ID to delete.
     * @return {@code true} if deletion succeeded; otherwise {@code false}.
     */
    @Override
    public boolean delete(UUID id) {
        log.debug("Deleting product {} from CSV", id);
        boolean deleted = super.deleteById(id.toString());
        if (deleted) {
            log.info("Product {} successfully deleted from CSV", id);
        } else {
            log.warn("Product {} not found — unable to delete", id);
        }
        return deleted;
    }

    /**
     * Deletes all product records from the CSV file.
     */
    @Override
    public void deleteAll() {
        super.clean();
    }

    /**
     * Retrieves multiple products by their IDs.
     *
     * @param list the list of product UUIDs to fetch.
     * @return a list of matching products.
     */
    @Override
    public List<Product> findByIds(List<UUID> list) {
        log.debug("Finding {} products by IDs from CSV", list.size());
        List<Product> products = super.findByIds(list.stream().map(Objects::toString).collect(Collectors.toSet()));
        log.info("Fetched {} products from CSV by IDs", products.size());
        return products;
    }

    /**
     * Deserializes a CSV line into a {@link Product} object.
     *
     * @param line    the CSV line.
     * @param headers the header fields.
     * @return the deserialized product.
     */
    @Override
    public Product deserialize(String line, String[] headers) {
        return ProductCsvMapper.deserialize(line);
    }

    /**
     * Serializes a {@link Product} into a CSV line.
     *
     * @param entity the product entity to serialize.
     * @return a CSV-formatted string representing the product.
     */
    @Override
    public String serialize(Product entity) {
        return ProductCsvMapper.serialize(entity);
    }
}
