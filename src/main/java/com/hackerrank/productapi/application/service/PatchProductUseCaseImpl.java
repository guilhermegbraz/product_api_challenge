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
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import static com.hackerrank.productapi.application.port.in.exception.ApplicationExceptionCode.*;
import static com.hackerrank.productapi.domain.exception.DomainExceptionCode.PRODUCT_CREATION_ERROR;
import static com.hackerrank.productapi.domain.exception.DomainExceptionCode.PRODUCT_PATCH_ERROR;

/**
 * {@code PatchProductUseCaseImpl} handles partial updates (PATCH operations)
 * for {@link Product} entities.
 * <p>
 * It validates incoming patch commands, retrieves the existing product,
 * applies field updates selectively, and persists the modified entity.
 * <p>
 * Exception handling is layered: domain errors, persistence failures, and validation violations
 * are all translated into structured {@link ApplicationException} objects.
 */
@Slf4j
public class PatchProductUseCaseImpl implements PatchProductUseCase {

    private final DetailProductUseCase detailProductUseCase;
    private final ProductRepository productRepository;
    private final List<Validator<ProductCommand>> validators;

    public PatchProductUseCaseImpl(
            DetailProductUseCase detailProductUseCase,
            ProductRepository productRepository,
            List<Validator<ProductCommand>> validators
    ) {
        this.detailProductUseCase = detailProductUseCase;
        this.productRepository = productRepository;
        this.validators = validators;
    }

    /**
     * Applies partial updates to a product identified by its ID, based on the provided patch command.
     *
     * @param id      the unique product identifier
     * @param command the patch command containing fields to update
     * @return the updated {@link Product} instance
     * @throws ApplicationException if validation, domain, or persistence errors occur
     */
    @Override
    public Product patchProduct(String id, PatchProductCommand command) {
        log.info("Received request to patch product with ID: {}", id);

        List<ApplicationException> violations = validators.stream()
                .map(v -> v.checkViolations(command))
                .filter(Objects::nonNull)
                .toList();

        if (!violations.isEmpty()) {
            log.warn("Validation failed for patch command on product ID {}: {} violations", id, violations.size());
            throw new ApplicationException(PRODUCT_CREATION_ERROR, violations, ExceptionType.DOMAIN_VALIDATION);
        }
        Product existing = detailProductUseCase.detailProduct(id);
        log.debug("Existing product retrieved for patching: {}", existing);
        try {
            Product updated = applyPatch(existing, command);
            boolean wasProductUpdated = productRepository.update(updated);

            if (!wasProductUpdated) {
                log.warn("No product record updated for ID {}", id);
                throw new ApplicationException(
                        UNABLE_TO_UPDATE_PRODUCT,
                        id,
                        ExceptionType.RESOURCE_NOT_FOUND
                );
            }
            log.info("Successfully patched product with ID {}", id);
            return updated;

        } catch (DomainException e) {
            log.error("Domain error while patching product ID {}: {}", id, e.getMessage());
            throw new ApplicationException(PRODUCT_PATCH_ERROR, e.getErrors(), ExceptionType.DOMAIN_VALIDATION);
        } catch (PersistenceException e) {
            log.error("Persistence error while updating product ID {}", id, e);
            throw new ApplicationException(PRODUCT_PATCH_ERROR, List.of(e), ExceptionType.APPLICATION);
        }
    }

    private Product applyPatch(Product existing, PatchProductCommand cmd) {
        BigDecimal newPrice = null;
        try {
            if (cmd.getPrice() != null) {
                newPrice = new BigDecimalStringConverter().fromString(cmd.getPrice());
            }
        } catch (NumberFormatException ex) {
            log.warn("Invalid price format provided for product {}: {}", existing.getId(), cmd.getPrice());
        }

        return Product.createWithId(
                existing.getId(),
                Optional.ofNullable(cmd.getName()).orElse(existing.getName()),
                Optional.ofNullable(cmd.getDescription()).orElse(existing.getDescription()),
                Optional.ofNullable(newPrice).orElse(existing.getPrice()),
                Optional.ofNullable(cmd.getImageUrl()).orElse(existing.getImageUrl()),
                Optional.ofNullable(cmd.getRating()).map(Float::parseFloat).orElse(existing.getRating()),
                Optional.ofNullable(cmd.getSpecifications()).orElse(existing.getSpecifications())
        );
    }
}
