package com.hackerrank.productapi.configuration.product;

import com.hackerrank.productapi.adapter.out.persistence.csv.product.CsvProductRepository;
import com.hackerrank.productapi.application.port.in.model.PatchProductCommand;
import com.hackerrank.productapi.application.port.in.model.ProductCommand;
import com.hackerrank.productapi.application.port.in.usecase.CreateProductUseCase;
import com.hackerrank.productapi.application.port.in.usecase.DetailProductUseCase;
import com.hackerrank.productapi.application.port.in.usecase.ListProductUseCase;
import com.hackerrank.productapi.application.port.out.ProductRepository;
import com.hackerrank.productapi.application.service.CreateProductUseCaseImpl;
import com.hackerrank.productapi.application.service.DetailProductUseCaseImpl;
import com.hackerrank.productapi.application.service.ListProductUseCaseImpl;
import com.hackerrank.productapi.application.service.PatchProductUseCaseImpl;
import com.hackerrank.productapi.application.validation.Validator;
import com.hackerrank.productapi.application.validation.product.BigDecimalParseValidator;
import com.hackerrank.productapi.application.validation.product.RatingParseValidator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class ProductConfiguration {

    @Bean
    CreateProductUseCase createProductUseCase(ProductRepository csvProductRepository, List<Validator<ProductCommand>> validators) {
        return new CreateProductUseCaseImpl(csvProductRepository, validators);
    }

    @Bean
    ProductRepository csvProductRepository() {
        return new CsvProductRepository();
    }

    @Bean
    ListProductUseCase listProductUseCaseImpl(ProductRepository csvProductRepository) {
        return new ListProductUseCaseImpl(csvProductRepository);
    }

    @Bean
    DetailProductUseCase detailProductUseCase(ProductRepository csvProductRepository) {
        return new DetailProductUseCaseImpl(csvProductRepository);
    }

    @Bean
    PatchProductUseCaseImpl patchProductUseCaseImpl(DetailProductUseCase detailProductUseCase, ProductRepository productRepository, List<Validator<ProductCommand>> validators) {
        return new PatchProductUseCaseImpl(detailProductUseCase, productRepository, validators);
    }

    @Bean
    List<Validator<ProductCommand>> validators() {
        return List.of(
                new RatingParseValidator(),
                new BigDecimalParseValidator()
        );
    }
}
