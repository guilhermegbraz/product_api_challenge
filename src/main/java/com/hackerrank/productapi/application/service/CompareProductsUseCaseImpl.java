package com.hackerrank.productapi.application.service;

import com.hackerrank.productapi.adapter.out.persistence.exception.PersistenceException;
import com.hackerrank.productapi.application.port.in.exception.ApplicationException;
import com.hackerrank.productapi.application.port.in.exception.ExceptionType;
import com.hackerrank.productapi.application.port.in.model.ComparisonItem;
import com.hackerrank.productapi.application.port.in.model.GeneralComparison;
import com.hackerrank.productapi.application.port.in.model.ProductComparisonResponse;
import com.hackerrank.productapi.application.port.in.usecase.CompareProductsUseCase;
import com.hackerrank.productapi.application.port.out.ProductRepository;
import com.hackerrank.productapi.domain.exception.DomainException;
import com.hackerrank.productapi.domain.model.Product;
import com.hackerrank.productapi.domain.utils.ReflectionUtils;

import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.*;
import java.util.stream.Collectors;

import static com.hackerrank.productapi.application.port.in.exception.ApplicationExceptionCode.MINIMUM_NUMBER_OF_PRODUCTS;
import static com.hackerrank.productapi.application.port.in.exception.ApplicationExceptionCode.UNABLE_TO_COMPARE_PRODUCTS;

@Slf4j
/**
 * {@code CompareProductsUseCaseImpl} is the use case responsible for comparing multiple products.
 * <p>
 * It fetches products from the repository, builds general and technical comparisons
 * (based on attributes and specifications), and returns a {@link ProductComparisonResponse}.
 * <p>
 * In case of persistence or domain errors, it throws an {@link ApplicationException}.
 */
public final class CompareProductsUseCaseImpl implements CompareProductsUseCase {

    private static final List<String> GENERAL_ATTRIBUTES = List.of("name", "price", "rating", "description");

    private final ProductRepository productRepository;

    public CompareProductsUseCaseImpl(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    /**
     * Compares products based on their attributes and specifications.
     *
     * @param ids list of product IDs to compare
     * @return a {@link ProductComparisonResponse} containing the detailed comparison
     * @throws ApplicationException if a domain or persistence error occurs, or if fewer than two products are provided
     */
    @Override
    public ProductComparisonResponse compareProducts(List<String> ids) {
        log.debug("Starting product comparison for IDs: {}", ids);

        if (ids.size() < 2) {
            log.warn("Attempted to compare fewer than two products: {}", ids.size());
            throw new ApplicationException(
                    UNABLE_TO_COMPARE_PRODUCTS,
                    List.of(new ApplicationException(MINIMUM_NUMBER_OF_PRODUCTS, ExceptionType.DOMAIN_VALIDATION)),
                    ExceptionType.DOMAIN_VALIDATION
            );
        }

        try {
            List<UUID> uuidList = ids.stream().map(UUID::fromString).toList();
            log.info("Fetching products for comparison. Count: {}", uuidList.size());

            List<Product> products = productRepository.findByIds(uuidList);
            log.debug("Products retrieved successfully: {}", products.stream().map(Product::getId).toList());

            GeneralComparison generalAttributesComparison = buildAttributesComparison(products);
            GeneralComparison specificationsComparison = buildSpecificationsComparison(products);

            ProductComparisonResponse response =
                    new ProductComparisonResponse(products, generalAttributesComparison, specificationsComparison);

            log.info("Product comparison successfully completed for {} products.", products.size());
            return response;

        } catch (DomainException | PersistenceException e) {
            log.error("Error while comparing products: {}", e.getMessage(), e);
            throw new ApplicationException(
                    UNABLE_TO_COMPARE_PRODUCTS,
                    List.of(e),
                    e instanceof PersistenceException ? ExceptionType.APPLICATION : ExceptionType.DOMAIN_VALIDATION
            );
        }
    }

    private GeneralComparison buildAttributesComparison(List<Product> products) {
        log.debug("Building general attributes comparison for {} products.", products.size());

        List<ComparisonItem> items = GENERAL_ATTRIBUTES.stream()
                .map(attr -> ComparisonItem.builder()
                        .attribute(attr)
                        .values(products.stream().collect(Collectors.toMap(
                                p -> p.getId().toString(),
                                p -> Optional.ofNullable(ReflectionUtils.getStringValueByAttributeName(p, attr)).orElse("-")
                        )))
                        .build()
                )
                .toList();

        log.trace("General attribute comparison built successfully with {} attributes.", items.size());
        return new GeneralComparison(GENERAL_ATTRIBUTES, items);
    }

    private GeneralComparison buildSpecificationsComparison(List<Product> products) {
        log.debug("Building specifications comparison for {} products.", products.size());

        Set<String> allKeys = products.stream()
                .flatMap(p -> Optional.ofNullable(p.getSpecifications())
                        .orElse(Map.of())
                        .keySet()
                        .stream())
                .collect(Collectors.toCollection(TreeSet::new));

        List<ComparisonItem> valuesByField = allKeys.stream()
                .map(key -> ComparisonItem.builder()
                        .attribute(key)
                        .values(products.stream().collect(Collectors.toMap(
                                p -> p.getId().toString(),
                                p -> p.getSpecifications().getOrDefault(key, "-")
                        )))
                        .build()
                )
                .toList();

        log.trace("Specifications comparison built successfully with {} fields.", allKeys.size());
        return new GeneralComparison(new ArrayList<>(allKeys), valuesByField);
    }
}
