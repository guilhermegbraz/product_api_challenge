package com.hackerrank.productapi.domain.model;

import lombok.Getter;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;


@Getter
public class Product {
    private final UUID id;
    private String name;
    private String description;
    private BigDecimal price;
    private String imageUrl;
    private Float rating;
    private Map<String, String> specifications;

    private Product(UUID id, String name, String description, BigDecimal price, String imageUrl, Float rating, Map<String, String> specifications) {
        this.id = Optional.ofNullable(id).orElse(UUID.randomUUID());
        this.name = name;
        this.description = description;
        this.price = price;
        this.imageUrl = Optional.ofNullable(imageUrl).orElse("DEFAULT_IMAGE_URL");
        this.rating = Optional.ofNullable(rating).orElse(0.0f);
        this.specifications = Optional.ofNullable(specifications).orElse(new HashMap<>());
    }

    public static Product createWithoutId(String name, String description, BigDecimal price, String imageUrl, Float rating, Map<String, String> specifications) {
        return new Product(UUID.randomUUID(), name, description, price, imageUrl, rating, specifications);
    }

    public static Product createWithId(UUID id, String name, String description, BigDecimal price, String imageUrl, Float rating, Map<String, String> specifications) {
        return new Product(id, name, description, price, imageUrl, rating, specifications);
    }
}
