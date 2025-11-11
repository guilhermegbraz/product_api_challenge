package com.hackerrank.productapi.configuration.product;

import com.hackerrank.productapi.adapter.out.persistence.csv.product.CachedProductRepository;
import com.hackerrank.productapi.adapter.out.persistence.csv.product.CsvProductRepository;
import com.hackerrank.productapi.application.port.in.model.ProductCommand;
import com.hackerrank.productapi.application.port.in.usecase.*;
import com.hackerrank.productapi.application.port.out.ProductRepository;
import com.hackerrank.productapi.application.service.*;
import com.hackerrank.productapi.application.validation.Validator;
import com.hackerrank.productapi.application.validation.product.BigDecimalParseValidator;
import com.hackerrank.productapi.application.validation.product.RatingParseValidator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class ProductConfiguration {

    @Value("${app.csv-repository.file-path}")
    String csvFilePath;

    @Value("${app.local-cache.enabled}")
    boolean localCacheEnabled;

    @Value("${app.local-cache.max-size}") int maxCacheSize;
    @Value("${app.local-cache.ttl-seconds}") long ttlSeconds;

    @Bean
    ProductRepository csvProductRepository() {
        if (localCacheEnabled) {
            return new CachedProductRepository(new CsvProductRepository(csvFilePath), maxCacheSize, ttlSeconds);
        }
        return new CsvProductRepository(csvFilePath);
    }

    @Bean
    CreateProductUseCase createProductUseCase(ProductRepository csvProductRepository, List<Validator<ProductCommand>> validators) {
        return new CreateProductUseCaseImpl(csvProductRepository, validators);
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

    @Bean
    DeleteProductUseCase deleteProductUseCase(ProductRepository productRepository) {
        return new DeleteProductUseCaseImpl(productRepository);
    }

    @Bean
    CompareProductsUseCase compareProductsUseCase(ProductRepository productRepository) {
        return new CompareProductsUseCaseImpl(productRepository);
    }

    @Bean
    DeleteAllProductsUseCase deleteAllProductsUseCase(ProductRepository productRepository) {
        return new DeleteAllProductsUseCaseImpl(productRepository);
    }
}
