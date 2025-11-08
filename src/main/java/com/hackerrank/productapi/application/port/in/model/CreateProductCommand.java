package com.hackerrank.productapi.application.port.in.model;

import lombok.Builder;
import lombok.Getter;

import java.util.Map;

@Getter
@Builder
public class CreateProductCommand {
    private String name;
    private String description;
    private String price;
    private String imageUrl;
    private String rating;
    private Map<String, String> specifications;
}
