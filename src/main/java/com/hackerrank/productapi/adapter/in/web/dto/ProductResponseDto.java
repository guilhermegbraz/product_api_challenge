package com.hackerrank.productapi.adapter.in.web.dto;

import com.hackerrank.productapi.domain.model.Product;

import java.util.Map;

public record ProductResponseDto (
        String id,
        String name,
        String description,
        String price,
        String imageUrl,
        String rating,
        Map<String, String> specifications
) {
    public static ProductResponseDto from(Product product) {
       return new ProductResponseDto(
               product.getId().toString(),
               product.getName(),
               product.getDescription(),
               product.getPrice().toString(),
               product.getImageUrl(),
               product.getRating().toString(),
               product.getSpecifications()
       );
    }

}
