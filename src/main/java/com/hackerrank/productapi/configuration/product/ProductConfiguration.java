package com.hackerrank.productapi.configuration.product;

import com.hackerrank.productapi.adapter.out.persistence.csv.product.CsvProductRepository;
import com.hackerrank.productapi.application.port.in.usecase.CreateProductUseCase;
import com.hackerrank.productapi.application.port.in.usecase.DetailProductUseCase;
import com.hackerrank.productapi.application.port.in.usecase.ListProductUseCase;
import com.hackerrank.productapi.application.service.CreateProductUseCaseImpl;
import com.hackerrank.productapi.application.service.DetailProductUseCaseImpl;
import com.hackerrank.productapi.application.service.ListProductUseCaseImpl;
import com.hackerrank.productapi.application.validation.product.BigDecimalParseValidator;
import com.hackerrank.productapi.application.validation.product.RatingParseValidator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class ProductConfiguration {

    @Bean
    CreateProductUseCase createProductUseCase(CsvProductRepository csvProductRepository) {
        return new CreateProductUseCaseImpl(csvProductRepository, List.of(
                new RatingParseValidator(),
                new BigDecimalParseValidator()
                ));
    }

    @Bean
    CsvProductRepository csvProductRepository() {
        return new CsvProductRepository();
    }

    @Bean
    ListProductUseCase ListProductUseCaseImpl(CsvProductRepository csvProductRepository) {
        return new ListProductUseCaseImpl(csvProductRepository);
    }

    @Bean
    DetailProductUseCase detailProductUseCase(CsvProductRepository csvProductRepository) {
        return new DetailProductUseCaseImpl(csvProductRepository);
    }
}
