package com.hackerrank.productapi.application.service;

import com.hackerrank.productapi.application.port.in.CreateProductCommand;
import com.hackerrank.productapi.application.port.in.CreateProductUseCase;
import com.hackerrank.productapi.application.port.out.ProductRepository;
import com.hackerrank.productapi.domain.exception.DomainValidationException;
import com.hackerrank.productapi.domain.model.Product;
import com.hackerrank.productapi.domain.validation.Validator;

import java.util.List;
import java.util.UUID;

public class CreateProductUseCaseImpl implements CreateProductUseCase {

    private final List<Validator<CreateProductCommand>> validators;

    private final ProductRepository productRepository;

    public CreateProductUseCaseImpl(ProductRepository productRepository, List<Validator<CreateProductCommand>> validators) {
        this.validators = validators;
        this.productRepository = productRepository;
    }

    @Override
    public String createProduct(CreateProductCommand command) {
        List<String> errors = validators.stream()
                .flatMap(v -> v.validate(command).stream())
                .toList();

        if (!errors.isEmpty()) {
            throw new DomainValidationException(errors);
        }
        Product newProduct = Product.createWithoutId(
                command.getName(),
                command.getDescription(),
                command.getPrice(),
                command.getImageUrl(),
                command.getRating(),
                command.getSpecifications()
        );
        UUID newProductId = this.productRepository.save(newProduct);

        return newProductId.toString();
    }
}
