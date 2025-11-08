package com.hackerrank.productapi.application.port.in.model;

import lombok.Getter;
import lombok.experimental.SuperBuilder;

import java.util.Map;

@Getter
@SuperBuilder
public abstract class ProductCommand {
    private String name;
    private String description;
    private String price;
    private String imageUrl;
    private String rating;
    private Map<String, String> specifications;

    public abstract Boolean isPriceRequired();
    public abstract  Boolean isRatingRequired();
}
