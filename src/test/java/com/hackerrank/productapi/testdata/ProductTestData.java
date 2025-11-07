package com.hackerrank.productapi.testdata;

import com.hackerrank.productapi.application.port.in.CreateProductCommand;
import com.hackerrank.productapi.domain.model.Product;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ProductTestData {

    // Product 001 - Valid Product
    public static final String PRODUCT_NAME_1 = "Smartphone Samsung Galaxy S23";
    public static final String PRODUCT_DESCRIPTION_1 = "Smartphone premium with 256GB storage and 5G technology";
    public static final BigDecimal PRODUCT_PRICE_1 = new BigDecimal("4999.99");
    public static final String PRODUCT_IMAGE_URL_1 = "https://example.com/images/galaxy-s23.jpg";
    public static final float PRODUCT_RATING_1 = 4.5f;
    public static final Map<String, String> PRODUCT_001_SPECIFICATIONS = createDefaultSpecifications();

    // Product 002 - Mouse (Simple product with minimal specifications)
    public static final String PRODUCT_NAME_2 = "Wireless Mouse Logitech";
    public static final String PRODUCT_DESCRIPTION_2 = "Ergonomic wireless mouse with precision tracking";
    public static final BigDecimal PRODUCT_PRICE_2 = new BigDecimal("129.90");
    public static final String PRODUCT_IMAGE_URL_2 = "https://example.com/images/logitech-mouse.jpg";
    public static final float PRODUCT_RATING_2 = 4.3f;

    // Common test values
    public static final BigDecimal NEGATIVE_PRICE = new BigDecimal("-10.00");
    public static final BigDecimal ZERO_PRICE = BigDecimal.ZERO;
    public static final float RATING_ABOVE_LIMIT = 5.5f;
    public static final float RATING_AT_LIMIT = 5.0f;
    public static final float NEGATIVE_RATING = -1.0f;
    public static final float ZERO_RATING = 0.0f;
    public static final String BLANK_STRING = "   ";
    public static final String EMPTY_STRING = "";

    // Special test values
    public static final String PRODUCT_NAME_WITH_COMMAS = "Product with, comma, in name";
    public static final String PRODUCT_DESCRIPTION_WITH_COMMAS = "Description with, multiple, commas, everywhere";
    public static final String PRODUCT_NAME_WITH_SPECIAL_CHARS = "Product with \"quotes\" and special chars: @#$%";

    public static final BigDecimal EXPENSIVE_PRICE = new BigDecimal("99999.99");
    public static final BigDecimal CHEAP_PRICE = new BigDecimal("25.00");

    public static final float MAX_RATING = 5.0f;
    public static final float MID_RATING = 3.5f;

    // Specification keys and values
    public static final String SPEC_KEY_BRAND = "brand";
    public static final String SPEC_KEY_COLOR = "color";
    public static final String SPEC_KEY_STORAGE = "storage";
    public static final String SPEC_KEY_RAM = "ram";
    public static final String SPEC_KEY_PROCESSOR = "processor";
    public static final String SPEC_KEY_WEIGHT = "weight";
    public static final String SPEC_KEY_WARRANTY = "warranty";

    public static final String SPEC_VALUE_DELL = "Dell";
    public static final String SPEC_VALUE_SAMSUNG = "Samsung";

    public static final String SPEC_VALUE_LOGITECH = "Logitech";
    public static final String SPEC_VALUE_BLACK = "Black";
    public static final String SPEC_VALUE_WHITE = "White";
    public static final String SPEC_VALUE_512GB = "512GB SSD";
    public static final String SPEC_VALUE_16GB = "16GB DDR4";
    public static final String SPEC_VALUE_I7 = "Intel Core i7-11800H";



    private static Map<String, String> createDefaultSpecifications() {
        Map<String, String> specs = new HashMap<>();
        specs.put(SPEC_KEY_BRAND, SPEC_VALUE_SAMSUNG);
        specs.put(SPEC_KEY_COLOR, SPEC_VALUE_BLACK);
        specs.put("storage", "256GB");
        specs.put("ram", "8GB");
        return specs;
    }

    public static CreateProductCommand.CreateProductCommandBuilder product_001_ok() {
        return CreateProductCommand.builder()
                .name(PRODUCT_NAME_1)
                .description(PRODUCT_DESCRIPTION_1)
                .price(PRODUCT_PRICE_1)
                .imageUrl(PRODUCT_IMAGE_URL_1)
                .rating(PRODUCT_RATING_1)
                .specifications(new HashMap<>(PRODUCT_001_SPECIFICATIONS));
    }

    private ProductTestData() {
        // Utility class
    }


    /**
     * Creates a laptop product with full specifications.
     */
    public static Product createLaptopProduct() {
        return Product.createWithoutId(
                PRODUCT_NAME_1,
                PRODUCT_DESCRIPTION_1,
                PRODUCT_PRICE_1,
                PRODUCT_IMAGE_URL_1,
                PRODUCT_RATING_1,
                createLaptopSpecifications()
        );
    }

    /**
     * Creates a laptop product with specified ID.
     */
    public static Product createLaptopProductWithId(UUID id) {
        return Product.createWithId(
                id,
                PRODUCT_NAME_1,
                PRODUCT_DESCRIPTION_1,
                PRODUCT_PRICE_1,
                PRODUCT_IMAGE_URL_1,
                PRODUCT_RATING_1,
                createLaptopSpecifications()
        );
    }

    /**
     * Creates a mouse product with minimal specifications.
     */
    public static Product createMouseProduct() {
        return Product.createWithoutId(
                PRODUCT_NAME_2,
                PRODUCT_DESCRIPTION_2,
                PRODUCT_PRICE_2,
                PRODUCT_IMAGE_URL_2,
                PRODUCT_RATING_2,
                createMouseSpecifications()
        );
    }

    /**
     * Creates a product with null specifications.
     */
    public static Product createProductWithNullSpecifications() {
        return Product.createWithoutId(
                "Simple Product",
                "Simple Description",
                new BigDecimal("50.00"),
                null,
                MID_RATING,
                null
        );
    }

    /**
     * Creates a product with empty specifications map.
     */
    public static Product createProductWithEmptySpecifications() {
        return Product.createWithoutId(
                PRODUCT_NAME_2,
                "No specifications",
                CHEAP_PRICE,
                PRODUCT_IMAGE_URL_2,
                MID_RATING,
                new HashMap<>()
        );
    }

    /**
     * Creates a product with special characters in name and description.
     */
    public static Product createProductWithSpecialCharacters() {
        return Product.createWithoutId(
                PRODUCT_NAME_WITH_SPECIAL_CHARS,
                "Description with special chars: @#$%",
                new BigDecimal("150.00"),
                "http://example.com/special.jpg",
                4.2f,
                new HashMap<>()
        );
    }

    /**
     * Creates a product with commas in name and description (for CSV escaping tests).
     */
    public static Product createProductWithCommasInFields() {
        Map<String, String> specs = new HashMap<>();
        specs.put("note", "value, with, commas");

        return Product.createWithoutId(
                PRODUCT_NAME_WITH_COMMAS,
                PRODUCT_DESCRIPTION_WITH_COMMAS,
                new BigDecimal("99.99"),
                "http://example.com/comma-product.jpg",
                4.0f,
                specs
        );
    }

    /**
     * Creates a product with zero rating.
     */
    public static Product createProductWithZeroRating() {
        return Product.createWithoutId(
                "New Product",
                "No ratings yet",
                new BigDecimal("75.00"),
                "http://example.com/new.jpg",
                ZERO_RATING,
                new HashMap<>()
        );
    }

    /**
     * Creates a product with a maximum rating (5.0).
     */
    public static Product createProductWithMaxRating() {
        return Product.createWithoutId(
                "Excellent Product",
                "Perfect rating",
                new BigDecimal("999.99"),
                "http://example.com/excellent.jpg",
                MAX_RATING,
                new HashMap<>()
        );
    }

    /**
     * Creates an expensive product.
     */
    public static Product createExpensiveProduct() {
        return Product.createWithoutId(
                "Premium Workstation",
                "Top-tier professional workstation",
                EXPENSIVE_PRICE,
                "http://example.com/expensive.jpg",
                4.9f,
                createLaptopSpecifications()
        );
    }

    /**
     * Creates a laptop specifications map.
     */
    public static Map<String, String> createLaptopSpecifications() {
        Map<String, String> specs = new HashMap<>();
        specs.put(SPEC_KEY_BRAND, SPEC_VALUE_DELL);
        specs.put(SPEC_KEY_COLOR, SPEC_VALUE_BLACK);
        specs.put(SPEC_KEY_STORAGE, SPEC_VALUE_512GB);
        specs.put(SPEC_KEY_RAM, SPEC_VALUE_16GB);
        specs.put(SPEC_KEY_PROCESSOR, SPEC_VALUE_I7);
        return specs;
    }

    /**
     * Creates a mouse specifications map.
     */
    public static Map<String, String> createMouseSpecifications() {
        Map<String, String> specs = new HashMap<>();
        specs.put(SPEC_KEY_BRAND, SPEC_VALUE_LOGITECH);
        specs.put(SPEC_KEY_COLOR, SPEC_VALUE_WHITE);
        return specs;
    }
}

