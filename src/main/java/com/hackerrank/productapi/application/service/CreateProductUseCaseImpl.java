package com.hackerrank.productapi.application.service;

import com.hackerrank.productapi.adapter.out.persistence.exception.PersistenceException;
import com.hackerrank.productapi.application.port.in.exception.ApplicationException;
import com.hackerrank.productapi.application.port.in.exception.ExceptionType;
import com.hackerrank.productapi.application.port.in.model.CreateProductCommand;
import com.hackerrank.productapi.application.port.in.model.ProductCommand;
import com.hackerrank.productapi.application.port.in.usecase.CreateProductUseCase;
import com.hackerrank.productapi.application.port.out.ProductRepository;
import com.hackerrank.productapi.application.validation.Validator;
import com.hackerrank.productapi.domain.exception.DomainException;
import com.hackerrank.productapi.domain.model.Product;
import javafx.util.converter.BigDecimalStringConverter;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

import static com.hackerrank.productapi.application.port.in.exception.ApplicationExceptionCode.PERSISTENCE_ERROR;
import static com.hackerrank.productapi.domain.exception.DomainExceptionCode.PRODUCT_CREATION_ERROR;

@Slf4j
/**
 * {@code CreateProductUseCaseImpl} handles the process of creating a new {@link Product}.
 * <p>
 * It validates the input command using provided validators, creates the domain object,
 * persists it using the {@link ProductRepository}, and returns the generated product ID.
 * <p>
 * This class encapsulates domain and application-level exception handling, logging, and validation orchestration.
 */
public class CreateProductUseCaseImpl implements CreateProductUseCase {

    private final List<Validator<ProductCommand>> validators;
    private final ProductRepository productRepository;

    public CreateProductUseCaseImpl(ProductRepository productRepository, List<Validator<ProductCommand>> validators) {
        this.validators = validators;
        this.productRepository = productRepository;
    }

    /**
     * Creates a new product based on the given command.
     * <p>
     * This method performs:
     * <ul>
     *   <li>Input validation via registered validators</li>
     *   <li>Domain object creation</li>
     *   <li>Persistence of the new product</li>
     * </ul>
     *
     * @param command the {@link CreateProductCommand} containing product details
     * @return the generated product ID as a String
     * @throws ApplicationException if validation fails, domain rules are violated, or persistence errors occur
     */
    @Override
    public String createProduct(CreateProductCommand command) {
        log.info("Starting product creation for request: {}", command);

        List<ApplicationException> violations = validators.stream()
                .map(v -> v.checkViolations(command))
                .filter(Objects::nonNull)
                .toList();
        if (!violations.isEmpty()) {
            log.warn("Product creation validation failed. Violations found: {}", violations.size());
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

            UUID newProductId = productRepository.save(newProduct);
            log.info("Product successfully created with ID: {}", newProductId);

            return newProductId.toString();

        } catch (DomainException e) {
            log.error("Domain validation failed while creating product: {}", e.getMessage(), e);
            throw new ApplicationException(e.getMessage(), e.getErrors(), ExceptionType.DOMAIN_VALIDATION);

        } catch (PersistenceException e) {
            log.error("Persistence error occurred while saving product: {}", e.getMessage(), e);
            throw new ApplicationException(PERSISTENCE_ERROR, List.of(e), ExceptionType.APPLICATION);
        }
    }
}
