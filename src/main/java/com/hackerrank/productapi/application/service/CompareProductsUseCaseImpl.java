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

import java.util.*;
import java.util.stream.Collectors;

import static com.hackerrank.productapi.application.port.in.exception.ApplicationExceptionCode.MINIMUM_NUMBER_OF_PRODUCTS;
import static com.hackerrank.productapi.application.port.in.exception.ApplicationExceptionCode.UNABLE_TO_COMPARE_PRODUCTS;

public final class CompareProductsUseCaseImpl implements CompareProductsUseCase {

    private final ProductRepository productRepository;
    private static final List<String> GENERAL_ATTRIBUTES = List.of("name", "price", "rating", "description");

    public CompareProductsUseCaseImpl(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    public ProductComparisonResponse compareProducts(List<String> ids) {
        if (ids.size() < 2) {
            throw new ApplicationException(
                    UNABLE_TO_COMPARE_PRODUCTS,
                    List.of(new ApplicationException(MINIMUM_NUMBER_OF_PRODUCTS, ExceptionType.DOMAIN_VALIDATION)),
                    ExceptionType.DOMAIN_VALIDATION
            );
        }
        try {
            List<Product> products = productRepository.findByIds(ids.stream().map(UUID::fromString).toList());

            GeneralComparison attributesComparison = buildAttributesComparison(products);

            GeneralComparison specificationsComparison = buildSpecificationsComparison(products);

            return new ProductComparisonResponse(products, attributesComparison, specificationsComparison);
        } catch (DomainException | PersistenceException e) {
            throw new ApplicationException(
                    UNABLE_TO_COMPARE_PRODUCTS,
                    List.of(e),
                    e instanceof PersistenceException ? ExceptionType.APPLICATION : ExceptionType.DOMAIN_VALIDATION
            );
        }
    }

    private GeneralComparison buildAttributesComparison(List<Product> products) {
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

        return new GeneralComparison(GENERAL_ATTRIBUTES, items);
    }

    private GeneralComparison buildSpecificationsComparison(List<Product> products) {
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

        return new GeneralComparison(new ArrayList<>(allKeys), valuesByField);
    }

}
