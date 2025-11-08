package com.hackerrank.productapi.adapter.in.web.dto;

import com.hackerrank.productapi.application.port.in.model.CreateProductCommand;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateProductCmdDto {
    @NotBlank
    String name;
    @NotBlank
    String description;
    @NotBlank
    String price;
    String imageUrl;
    @NotBlank
    String rating;
    Map<String, String> specifications;

    public CreateProductCommand toProductCommand() {
        return CreateProductCommand.builder()
                .name(name)
                .description(description)
                .price(price)
                .imageUrl(imageUrl)
                .rating(rating)
                .specifications(specifications)
                .build();
    }
}
