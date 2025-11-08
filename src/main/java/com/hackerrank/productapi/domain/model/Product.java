package com.hackerrank.productapi.domain.model;

import com.hackerrank.productapi.domain.exception.DomainException;
import lombok.Getter;
import lombok.ToString;

import java.math.BigDecimal;
import java.util.*;

import static com.hackerrank.productapi.domain.exception.DomainExceptionCode.*;

/**
 * Product domain entity.
 * Encapsulates all business rules and invariants.
 * A Product instance is always in a valid state.
 */
@Getter
@ToString
public class Product {
    private final UUID id;
    private String name;
    private String description;
    private BigDecimal price;
    private String imageUrl;
    private Float rating;
    private Map<String, String> specifications;

    // Business constraints
    private static final String DEFAULT_IMAGE_URL = "DEFAULT_IMAGE_URL";
    private static final float DEFAULT_RATING = 0.0f;
    private static final float MIN_RATING = 0.0f;
    private static final float MAX_RATING = 5.0f;
    private static final BigDecimal MIN_PRICE = BigDecimal.ZERO;

    private Product(UUID id, String name, String description, BigDecimal price,
                    String imageUrl, Float rating, Map<String, String> specifications) {
        // SEMPRE valida antes de atribuir
        validateInvariants(name, description, price, rating);

        this.id = Objects.requireNonNull(id, "Product ID cannot be null");
        this.name = name;
        this.description = description;
        this.price = price;
        this.imageUrl = imageUrl != null ? imageUrl : DEFAULT_IMAGE_URL;
        this.rating = rating != null ? rating : DEFAULT_RATING;
        this.specifications = specifications != null ? new HashMap<>(specifications) : new HashMap<>();
    }

    public static Product createWithoutId(String name, String description, BigDecimal price, String imageUrl, Float rating, Map<String, String> specifications) {
        return new Product(UUID.randomUUID(), name, description, price, imageUrl, rating, specifications);
    }

    public static Product createWithId(UUID id, String name, String description, BigDecimal price, String imageUrl, Float rating, Map<String, String> specifications) {
        return new Product(id, name, description, price, imageUrl, rating, specifications);
    }

    private static void validateInvariants(String name, String description, BigDecimal price, Float rating) {
        List<String> errors = new ArrayList<>();

        if (name == null || name.isBlank()) {
            errors.add(PRODUCT_NAME_REQUIRED);
        }
        if (description == null || description.isBlank()) {
            errors.add(PRODUCT_DESCRIPTION_REQUIRED);
        }
        if (price == null) {
            errors.add(PRODUCT_PRICE_REQUIRED);
        }

        if (rating> 5.0) {
            errors.add(PRODUCT_RATING_LIMIT);
        }

        if (price != null && price.compareTo(BigDecimal.ZERO) < 0) {
            errors.add(PRODUCT_PRICE_NEGATIVE_ERROR);
        }
        if (rating < 0) {
            errors.add(PRODUCT_RATING_NEGATIVE_ERROR);
        }

        if (!errors.isEmpty()) {
            throw new DomainException(PRODUCT_CREATION_ERROR, errors.stream().map(DomainException::new).toList());
        }
    }


}
