package com.hackerrank.productapi.configuration.product;

import com.hackerrank.productapi.adapter.out.persistence.csv.product.CsvProductRepository;
import com.hackerrank.productapi.application.port.in.CreateProductUseCase;
import com.hackerrank.productapi.application.service.CreateProductUseCaseImpl;
import com.hackerrank.productapi.domain.validation.product.NonNegativeValuesValidator;
import com.hackerrank.productapi.domain.validation.product.RatingLimitValidator;
import com.hackerrank.productapi.domain.validation.product.RequiredFieldsValidator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class ProductConfiguration {

    @Bean
    CreateProductUseCase createProductUseCase() {
        return new CreateProductUseCaseImpl(new CsvProductRepository(), List.of(
                new RequiredFieldsValidator(),
                new RatingLimitValidator(),
                new NonNegativeValuesValidator()
                ));
    }
}
