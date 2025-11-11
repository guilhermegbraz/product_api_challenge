package com.hackerrank.productapi.application.service;

import com.hackerrank.productapi.adapter.out.persistence.exception.PersistenceException;
import com.hackerrank.productapi.application.port.in.exception.ApplicationException;
import com.hackerrank.productapi.application.port.in.exception.ExceptionType;
import com.hackerrank.productapi.application.port.in.usecase.DetailProductUseCase;
import com.hackerrank.productapi.application.port.out.ProductRepository;
import com.hackerrank.productapi.domain.exception.DomainException;
import com.hackerrank.productapi.domain.model.Product;
import com.hackerrank.productapi.domain.utils.ProductUtils;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.UUID;

import static com.hackerrank.productapi.application.port.in.exception.ApplicationExceptionCode.PRODUCT_NOT_FOUND;
import static com.hackerrank.productapi.application.port.in.exception.ApplicationExceptionCode.UNABLE_TO_SEARCH_PRODUCT;

@Slf4j
/**
 * {@code DetailProductUseCaseImpl} retrieves detailed information about a {@link Product}
 * based on its unique identifier.
 * <p>
 * This use case validates the product ID format, queries the repository for the product,
 * and handles domain and persistence-level exceptions consistently.
 */
public class DetailProductUseCaseImpl implements DetailProductUseCase {

    private final ProductRepository productRepository;

    public DetailProductUseCaseImpl(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    /**
     * Retrieves detailed information about a product by its unique ID.
     * <p>
     * Steps performed:
     * <ul>
     *   <li>Validates the product ID format</li>
     *   <li>Fetches the product from the repository</li>
     *   <li>Throws an exception if the product is not found or an error occurs</li>
     * </ul>
     *
     * @param id the product ID to retrieve
     * @return the corresponding {@link Product}
     * @throws ApplicationException if the ID is invalid, the product is not found, or a persistence error occurs
     */
    @Override
    public Product detailProduct(String id) {
        log.info("Fetching product details for ID: {}", id);

        try {
            UUID productId = ProductUtils.parseProductId(id);

            Product product = productRepository.findById(productId)
                    .orElseThrow(() -> {
                        log.warn("Product not found for ID: {}", id);
                        return new ApplicationException(PRODUCT_NOT_FOUND, id, ExceptionType.RESOURCE_NOT_FOUND);
                    });

            log.info("Product details successfully retrieved for ID: {}", id);
            return product;

        } catch (DomainException e) {
            log.error("Invalid product ID format: {}", id, e);
            throw new ApplicationException(
                    UNABLE_TO_SEARCH_PRODUCT,
                    List.of(e),
                    ExceptionType.DOMAIN_VALIDATION
            );

        } catch (PersistenceException e) {
            log.error("Persistence error while fetching product details for ID: {}", id, e);
            throw new ApplicationException(
                    UNABLE_TO_SEARCH_PRODUCT,
                    List.of(e),
                    ExceptionType.APPLICATION
            );
        }
    }
}
