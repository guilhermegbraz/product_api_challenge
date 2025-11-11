package com.hackerrank.productapi.application.service;

import com.hackerrank.productapi.adapter.out.persistence.exception.PersistenceException;
import com.hackerrank.productapi.application.port.in.exception.ApplicationException;
import com.hackerrank.productapi.application.port.in.exception.ExceptionType;
import com.hackerrank.productapi.application.port.in.usecase.DeleteProductUseCase;
import com.hackerrank.productapi.application.port.out.ProductRepository;
import com.hackerrank.productapi.domain.exception.DomainException;
import com.hackerrank.productapi.domain.utils.ProductUtils;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.UUID;

import static com.hackerrank.productapi.application.port.in.exception.ApplicationExceptionCode.PRODUCT_NOT_FOUND;
import static com.hackerrank.productapi.application.port.in.exception.ApplicationExceptionCode.UNABLE_TO_DELETE_PRODUCT;
import static com.hackerrank.productapi.domain.exception.DomainExceptionCode.PRODUCT_INVALID_ID_FORMAT;


/**
 * {@code DeleteProductUseCaseImpl} handles the deletion of a {@link com.hackerrank.productapi.domain.model.Product}
 * identified by its unique ID.
 * <p>
 * This class validates the provided ID format, attempts to delete the product via the repository,
 * and handles both domain and persistence-level exceptions.
 */
@Slf4j
public class DeleteProductUseCaseImpl implements DeleteProductUseCase {

    private final ProductRepository productRepository;

    public DeleteProductUseCaseImpl(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    /**
     * Deletes a product by its ID.
     * <p>
     * Steps performed:
     * <ul>
     *   <li>Validates the product ID format</li>
     *   <li>Invokes repository deletion</li>
     *   <li>Handles domain, validation, and persistence errors</li>
     * </ul>
     *
     * @param id the product ID to be deleted
     * @throws ApplicationException if the product is not found, ID format is invalid, or a persistence error occurs
     */
    @Override
    public void deleteProduct(String id) {
        log.info("Starting deletion for product ID: {}", id);

        try {
            UUID productId = ProductUtils.parseProductId(id);
            boolean wasProductDeleted = productRepository.delete(productId);

            if (!wasProductDeleted) {
                log.warn("Product deletion failed — product not found for ID: {}", id);
                throw new ApplicationException(
                        UNABLE_TO_DELETE_PRODUCT,
                        id,
                        List.of(new ApplicationException(PRODUCT_NOT_FOUND, id, ExceptionType.DOMAIN_VALIDATION)),
                        ExceptionType.RESOURCE_NOT_FOUND
                );
            }

            log.info("Product successfully deleted with ID: {}", id);

        } catch (DomainException e) {
            log.error("Invalid product ID format: {}", id, e);
            throw new ApplicationException(
                    UNABLE_TO_DELETE_PRODUCT,
                    List.of(new DomainException(PRODUCT_INVALID_ID_FORMAT)),
                    ExceptionType.DOMAIN_VALIDATION
            );

        } catch (PersistenceException e) {
            log.error("Persistence error occurred while deleting product ID: {}", id, e);
            throw new ApplicationException(UNABLE_TO_DELETE_PRODUCT, List.of(e), ExceptionType.APPLICATION);
        }
    }
}
