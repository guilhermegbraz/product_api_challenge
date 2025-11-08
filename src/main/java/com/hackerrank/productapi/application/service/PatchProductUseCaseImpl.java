package com.hackerrank.productapi.application.service;

import com.hackerrank.productapi.adapter.out.persistence.exception.PersistenceException;
import com.hackerrank.productapi.application.port.in.exception.ApplicationException;
import com.hackerrank.productapi.application.port.in.exception.ExceptionType;
import com.hackerrank.productapi.application.port.in.model.PatchProductCommand;
import com.hackerrank.productapi.application.port.in.model.ProductCommand;
import com.hackerrank.productapi.application.port.in.usecase.DetailProductUseCase;
import com.hackerrank.productapi.application.port.in.usecase.PatchProductUseCase;
import com.hackerrank.productapi.application.port.out.ProductRepository;
import com.hackerrank.productapi.application.validation.Validator;
import com.hackerrank.productapi.domain.exception.DomainException;
import com.hackerrank.productapi.domain.model.Product;
import javafx.util.converter.BigDecimalStringConverter;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

import static com.hackerrank.productapi.application.port.in.exception.ApplicationExceptionCode.*;
import static com.hackerrank.productapi.domain.exception.DomainExceptionCode.PRODUCT_CREATION_ERROR;
import static com.hackerrank.productapi.domain.exception.DomainExceptionCode.PRODUCT_PATCH_ERROR;

public class PatchProductUseCaseImpl implements PatchProductUseCase {

    private final DetailProductUseCase detailProductUseCase;
    private final ProductRepository productRepository;
    private final List<Validator<ProductCommand>> validators;

    public PatchProductUseCaseImpl(DetailProductUseCase detailProductUseCase, ProductRepository productRepository, List<Validator<ProductCommand>> validators) {
        this.detailProductUseCase = detailProductUseCase;
        this.productRepository = productRepository;
        this.validators = validators;
    }


    @Override
    public Product patchProduct(String id, PatchProductCommand command) {
        List<ApplicationException> violations = validators.stream()
                .map(v -> v.checkViolations(command))
                .filter(Objects::nonNull)
                .toList();

        if (!violations.isEmpty()) {
            throw new ApplicationException(PRODUCT_CREATION_ERROR, violations, ExceptionType.DOMAIN_VALIDATION);
        }

        Product existing = detailProductUseCase.detailProduct(id);

        try {
            Product updated = applyPatch(existing, command);
            boolean wasProductUpdated = productRepository.update(updated);

            if (!wasProductUpdated) {
                throw new ApplicationException(
                        UNABLE_TO_UPDATE_PRODUCT,
                        id,
                        ExceptionType.RESOURCE_NOT_FOUND
                );
            }

            return updated;
        }  catch (DomainException e) {
            throw new ApplicationException(PRODUCT_PATCH_ERROR, e.getErrors(), ExceptionType.DOMAIN_VALIDATION);
        } catch (PersistenceException e) {
            throw new ApplicationException(PRODUCT_PATCH_ERROR, List.of(e), ExceptionType.APPLICATION);
        }

    }

    private Product applyPatch(Product existing, PatchProductCommand cmd) {

        return Product.createWithId(
                existing.getId(),
                Optional.ofNullable(cmd.getName()).orElse(existing.getName()),
                Optional.ofNullable(cmd.getDescription()).orElse(existing.getDescription()),
                Optional.ofNullable(new BigDecimalStringConverter().fromString(cmd.getPrice())).orElse(existing.getPrice()),
                Optional.ofNullable(cmd.getImageUrl()).orElse(existing.getImageUrl()),
                Optional.ofNullable(cmd.getRating()).map(Float::parseFloat).orElse(existing.getRating()),
                Optional.ofNullable(cmd.getSpecifications()).orElse(existing.getSpecifications())
        );
    }
}
