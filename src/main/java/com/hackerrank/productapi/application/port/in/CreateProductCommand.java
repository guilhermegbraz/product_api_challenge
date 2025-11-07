package com.hackerrank.productapi.application.port.in;

import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.util.Map;

@Getter
@Builder
public class CreateProductCommand {
    private String name;
    private String description;
    private BigDecimal price;
    private String imageUrl;
    private float rating;
    private Map<String, String> specifications;
}
