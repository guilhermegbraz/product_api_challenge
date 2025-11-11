package com.hackerrank.productapi.application.service;

import com.hackerrank.productapi.adapter.out.persistence.exception.PersistenceException;
import com.hackerrank.productapi.application.port.in.exception.ApplicationException;
import com.hackerrank.productapi.application.port.in.exception.ExceptionType;
import com.hackerrank.productapi.application.port.in.model.PaginatedResponse;
import com.hackerrank.productapi.application.port.in.usecase.ListProductUseCase;
import com.hackerrank.productapi.application.port.out.ProductRepository;
import com.hackerrank.productapi.domain.model.Product;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

import static com.hackerrank.productapi.application.port.in.exception.ApplicationExceptionCode.LIST_PRODUCTS_ERROR;


/**
 * {@code ListProductUseCaseImpl} provides a paginated list of {@link Product} entities
 * by delegating database access to the {@link ProductRepository}.
 * <p>
 * It handles pagination logic and centralizes error handling for persistence layer failures.
 */
@Slf4j
public class ListProductUseCaseImpl implements ListProductUseCase {

    private final ProductRepository productRepository;

    public ListProductUseCaseImpl(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    /**
     * Retrieves a paginated list of products from the repository.
     * <p>
     * The method computes the offset based on the provided page and size parameters,
     * queries the repository for the subset of products, and builds a paginated response.
     *
     * @param page the current page number (1-indexed)
     * @param size the maximum number of items per page
     * @return a {@link PaginatedResponse} containing the products and pagination metadata
     * @throws ApplicationException if an error occurs while retrieving data from persistence layer
     */
    @Override
    public PaginatedResponse<Product> listProducts(int page, int size) {
        log.info("Listing products - page: {}, size: {}", page, size);

        try {
            int offset = (page - 1) * size;

            List<Product> products = productRepository.listProducts(offset, size);
            long totalElements = productRepository.count();

            log.debug("Fetched {} products from repository (offset={}, totalElements={})",
                    products.size(), offset, totalElements);

            PaginatedResponse<Product> response = PaginatedResponse.<Product>builder()
                    .data(products)
                    .page(page)
                    .size(products.size())
                    .limit(size)
                    .totalCount(totalElements)
                    .build();

            log.info("Successfully listed products for page {} ({} items)", page, products.size());
            return response;

        } catch (PersistenceException e) {
            log.error("Failed to list products - page: {}, size: {}", page, size, e);
            throw new ApplicationException(LIST_PRODUCTS_ERROR, List.of(e), ExceptionType.APPLICATION);
        }
    }
}
