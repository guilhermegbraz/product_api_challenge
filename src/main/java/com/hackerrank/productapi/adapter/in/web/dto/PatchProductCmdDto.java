package com.hackerrank.productapi.adapter.in.web.dto;

import com.hackerrank.productapi.application.port.in.model.CreateProductCommand;
import com.hackerrank.productapi.application.port.in.model.PatchProductCommand;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PatchProductCmdDto {
    String name;
    String description;
    String price;
    String imageUrl;
    String rating;
    Map<String, String> specifications;

    public PatchProductCommand toProductCommand() {
        return PatchProductCommand.builder()
                .name(name)
                .description(description)
                .price(price)
                .imageUrl(imageUrl)
                .rating(rating)
                .specifications(specifications)
                .build();
    }
}
