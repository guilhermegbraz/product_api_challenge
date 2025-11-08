package com.hackerrank.productapi.adapter.out.persistence.csv.product;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hackerrank.productapi.domain.model.Product;
import lombok.SneakyThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;

import static com.hackerrank.productapi.testdata.ProductTestData.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

class CsvProductRepositoryTest {

    @TempDir
    Path tempDir;

    private CsvProductRepository repository;
    private Path csvFilePath;

    @BeforeEach
    void setUp() {
        csvFilePath = tempDir.resolve("test-products.csv");
        repository = new CsvProductRepository(csvFilePath.toString());
    }

    @Test
    @DisplayName("Should save product and return UUID")
    void shouldSaveProductAndReturnUUID() {
        // Arrange
        Product product = createProduct1();

        // Act
        UUID savedId = repository.save(product);

        // Assert
        assertNotNull(savedId);
        assertEquals(product.getId(), savedId);
    }

    @Test
    @DisplayName("Should save multiple products")
    void shouldSaveMultipleProducts() {
        // Arrange
        Product product1 = createProduct1();
        Product product2 = createProduct2();

        // Act
        UUID id1 = repository.save(product1);
        UUID id2 = repository.save(product2);

        // Assert
        assertNotNull(id1);
        assertNotNull(id2);
        assertNotEquals(id1, id2);
    }

    @Test
    @DisplayName("Should serialize product to CSV line")
    void shouldSerializeProductToCsvLine() {
        // Arrange
        UUID productId = UUID.randomUUID();
        Product product = createProduct1WithId(productId);

        // Act
        String csvLine = repository.serialize(product);

        // Assert
        assertNotNull(csvLine);
        assertTrue(csvLine.contains(productId.toString()));
        assertTrue(csvLine.contains(PRODUCT_NAME_1));
        assertTrue(csvLine.contains(PRODUCT_DESCRIPTION_1));
        assertTrue(csvLine.contains(PRODUCT_PRICE_1));
        assertTrue(csvLine.contains(PRODUCT_IMAGE_URL_1));
        assertTrue(csvLine.contains(PRODUCT_RATING_1));
    }

    @Test
    @DisplayName("Should deserialize CSV line to Product")
    @SneakyThrows
    void shouldDeserializeCsvLineToProduct() {
        // Arrange
        ObjectMapper objectMapper = new ObjectMapper();
        UUID productId = UUID.randomUUID();
        String csvLine = String.format("%s,%s,%s,%s,%s,%s,\"%s\"",
                productId,
                PRODUCT_NAME_2,
                PRODUCT_DESCRIPTION_2,
                PRODUCT_PRICE_2,
                PRODUCT_IMAGE_URL_2,
                PRODUCT_RATING_2,
                objectMapper.writeValueAsString(createDefaultSpecifications())
        );
        String[] headers = {"id", "name", "description", "price", "imageUrl", "rating", "specifications"};

        // Act
        Product product = repository.deserialize(csvLine, headers);

        // Assert
        assertNotNull(product);
        assertEquals(productId, product.getId());
        assertEquals(PRODUCT_NAME_2, product.getName());
        assertEquals(PRODUCT_DESCRIPTION_2, product.getDescription());
        assertEquals(PRODUCT_PRICE_2, product.getPrice().toString());
        assertEquals(PRODUCT_IMAGE_URL_2, product.getImageUrl());
        assertEquals(PRODUCT_RATING_2, product.getRating().toString());
        assertEquals(createDefaultSpecifications(), product.getSpecifications());
    }

    @Test
    @DisplayName("Should handle product with null specifications")
    void shouldHandleProductWithNullSpecifications() {
        // Arrange
        Product product = createProductWithNullSpecifications();

        // Act
        UUID savedId = repository.save(product);
        List<Product> persistedProducts = this.repository.listProducts(0, 1);

        // Assert
        assertNotNull(savedId);
        assertEquals(1, persistedProducts.size());
        assertThat(product)
                .usingRecursiveComparison()
                .isEqualTo(persistedProducts.getFirst());
    }

    @Test
    @DisplayName("Should serialize and deserialize product maintaining data integrity")
    void shouldSerializeAndDeserializeMaintainingDataIntegrity() {
        // Arrange
        UUID originalId = UUID.randomUUID();
        Product originalProduct = createProduct1WithId(originalId);

        String[] headers = {"id", "name", "description", "price", "imageUrl", "rating", "specifications"};

        // Act
        String serialized = repository.serialize(originalProduct);
        Product deserialized = repository.deserialize(serialized, headers);

        // Assert
        assertEquals(originalProduct.getId(), deserialized.getId());
        assertEquals(originalProduct.getName(), deserialized.getName());
        assertEquals(originalProduct.getDescription(), deserialized.getDescription());
        assertEquals(originalProduct.getPrice(), deserialized.getPrice());
        assertEquals(originalProduct.getImageUrl(), deserialized.getImageUrl());
        assertEquals(originalProduct.getRating(), deserialized.getRating());
    }

    @Test
    @DisplayName("Should handle product with special characters in name and description")
    void shouldHandleSpecialCharacters() {
        // Arrange
        Product product = createProductWithSpecialCharacters();

        // Act
        UUID savedId = repository.save(product);

        // Assert
        assertNotNull(savedId);
    }

    @Test
    @DisplayName("Should handle product with zero rating")
    void shouldHandleZeroRating() {
        // Arrange
        Product product = createProductWithZeroRating();

        // Act
        UUID savedId = repository.save(product);

        // Assert
        assertNotNull(savedId);
    }

    @Test
    @DisplayName("Should handle product with maximum rating")
    void shouldHandleMaximumRating() {
        // Arrange
        Product product = createProductWithMaxRating();

        // Act
        UUID savedId = repository.save(product);

        // Assert
        assertNotNull(savedId);
    }

    @Test
    @DisplayName("Should handle product with large price value")
    void shouldHandleLargePriceValue() {
        // Arrange
        Product product = createExpensiveProduct();

        // Act
        UUID savedId = repository.save(product);

        // Assert
        assertNotNull(savedId);
    }

    @Test
    @DisplayName("Should handle product with empty specifications map")
    void shouldHandleEmptySpecifications() {
        // Arrange
        Product product = createProductWithEmptySpecifications();

        // Act
        UUID savedId = repository.save(product);

        // Assert
        assertNotNull(savedId);
    }

    @Test
    @DisplayName("Should handle product with multiple specifications")
    void shouldHandleMultipleSpecifications() {
        // Arrange
        Product product = createProduct1();

        // Act
        UUID savedId = repository.save(product);

        // Assert
        assertNotNull(savedId);
    }

    @Test
    @DisplayName("Should handle concurrent saves - thread safety")
    void shouldHandleConcurrentSaves() throws InterruptedException {
        // Arrange
        int threadCount = 5;
        Thread[] threads = new Thread[threadCount];
        UUID[] savedIds = new UUID[threadCount];

        // Act
        for (int i = 0; i < threadCount; i++) {
            final int index = i;
            threads[i] = new Thread(() -> {
                Product product = Product.createWithoutId(
                        "Product " + index,
                        "Description " + index,
                        new BigDecimal(String.valueOf(100 + index)),
                        "http://example.com/" + index + ".jpg",
                        4.0f,
                        new HashMap<>()
                );
                savedIds[index] = repository.save(product);
            });
            threads[i].start();
        }

        // Wait for all threads to complete
        for (Thread thread : threads) {
            thread.join();
        }

        // Assert
        for (UUID id : savedIds) {
            assertNotNull(id);
        }

        // All IDs should be unique
        long uniqueIds = java.util.Arrays.stream(savedIds).distinct().count();
        assertEquals(threadCount, uniqueIds);
    }

    @Test
    @DisplayName("Should handle CSV fields with commas inside quotes")
    void shouldHandleCommasInFields() {
        // Arrange
        Product product = createProductWithCommasInFields();

        String[] headers = {"id", "name", "description", "price", "imageUrl", "rating", "specifications"};

        // Act
        String serialized = repository.serialize(product);
        Product deserialized = repository.deserialize(serialized, headers);

        // Assert
        assertEquals(product.getName(), deserialized.getName());
        assertEquals(product.getDescription(), deserialized.getDescription());
    }

    @Test
    @DisplayName("Should verify CSV file is created with header")
    void shouldVerifyCsvFileCreatedWithHeader() throws IOException {
        // Assert
        assertTrue(Files.exists(csvFilePath));

        List<String> lines = Files.readAllLines(csvFilePath);
        assertFalse(lines.isEmpty());

        String header = lines.get(0);
        assertTrue(header.contains("id"));
        assertTrue(header.contains("name"));
        assertTrue(header.contains("description"));
        assertTrue(header.contains("price"));
    }

    @Test
    @DisplayName("Should append products to existing CSV file")
    void shouldAppendProductsToExistingFile() throws IOException {
        // Arrange
        Product product1 = createProduct1();
        Product product2 = createProduct2();

        // Act
        repository.save(product1);
        repository.save(product2);

        // Assert
        List<String> lines = Files.readAllLines(csvFilePath);
        assertEquals(3, lines.size()); // header + 2 products
    }
}