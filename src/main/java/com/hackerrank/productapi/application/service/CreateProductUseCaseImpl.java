package com.hackerrank.productapi.application.service;

import com.hackerrank.productapi.adapter.out.persistence.exception.PersistenceException;
import com.hackerrank.productapi.application.port.in.exception.ExceptionType;
import com.hackerrank.productapi.application.port.in.model.CreateProductCommand;
import com.hackerrank.productapi.application.port.in.model.ProductCommand;
import com.hackerrank.productapi.application.port.in.usecase.CreateProductUseCase;
import com.hackerrank.productapi.application.port.in.exception.ApplicationException;
import com.hackerrank.productapi.application.port.out.ProductRepository;
import com.hackerrank.productapi.application.validation.Validator;
import com.hackerrank.productapi.domain.exception.DomainException;
import com.hackerrank.productapi.domain.model.Product;
import javafx.util.converter.BigDecimalStringConverter;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

import static com.hackerrank.productapi.application.port.in.exception.ApplicationExceptionCode.PERSISTENCE_ERROR;
import static com.hackerrank.productapi.domain.exception.DomainExceptionCode.PRODUCT_CREATION_ERROR;

public class CreateProductUseCaseImpl implements CreateProductUseCase {

    private final List<Validator<ProductCommand>> validators;

    private final ProductRepository productRepository;

    public CreateProductUseCaseImpl(ProductRepository productRepository, List<Validator<ProductCommand>> validators) {
        this.validators = validators;
        this.productRepository = productRepository;
    }

    @Override
    public String createProduct(CreateProductCommand command) {
        List<ApplicationException> violations = validators.stream()
                .map(v -> v.checkViolations(command))
                .filter(Objects::nonNull)
                .toList();

        if (!violations.isEmpty()) {
            throw new ApplicationException(PRODUCT_CREATION_ERROR, violations, ExceptionType.DOMAIN_VALIDATION);
        }
        try {
            Product newProduct = Product.createWithoutId(
                    command.getName(),
                    command.getDescription(),
                    new BigDecimalStringConverter().fromString(command.getPrice()),
                    command.getImageUrl(),
                    Float.parseFloat(command.getRating()),
                    command.getSpecifications()
            );
            UUID newProductId = this.productRepository.save(newProduct);


            return newProductId.toString();
        } catch (DomainException e) {
            throw new ApplicationException(e.getMessage(), e.getErrors(), ExceptionType.DOMAIN_VALIDATION);
        } catch (PersistenceException e) {
            throw new ApplicationException(PERSISTENCE_ERROR, List.of(e), ExceptionType.APPLICATION);
        }

    }
}
