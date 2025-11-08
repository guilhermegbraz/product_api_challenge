package com.hackerrank.productapi.application.service;

import com.hackerrank.productapi.adapter.out.persistence.exception.PersistenceException;
import com.hackerrank.productapi.application.port.in.exception.ApplicationException;
import com.hackerrank.productapi.application.port.in.exception.ExceptionType;
import com.hackerrank.productapi.application.port.in.usecase.DetailProductUseCase;
import com.hackerrank.productapi.application.port.out.ProductRepository;
import com.hackerrank.productapi.domain.exception.DomainException;
import com.hackerrank.productapi.domain.model.Product;
import com.hackerrank.productapi.domain.utils.ProductUtils;

import java.util.List;
import java.util.UUID;

import static com.hackerrank.productapi.application.port.in.exception.ApplicationExceptionCode.PRODUCT_NOT_FOUND;
import static com.hackerrank.productapi.application.port.in.exception.ApplicationExceptionCode.UNABLE_TO_SEARCH_PRODUCT;
import static com.hackerrank.productapi.domain.exception.DomainExceptionCode.PRODUCT_INVALID_ID_FORMAT;

public class DetailProductUseCaseImpl implements DetailProductUseCase {

    private final ProductRepository productRepository;

    public DetailProductUseCaseImpl(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    public Product detailProduct(String id) {
        try {
            UUID productId = ProductUtils.parseProductId(id);

            return productRepository.findById(productId)
                    .orElseThrow(() -> new ApplicationException(PRODUCT_NOT_FOUND, id, ExceptionType.RESOURCE_NOT_FOUND));

        } catch (DomainException e) {
            throw new ApplicationException(
                    UNABLE_TO_SEARCH_PRODUCT,
                    List.of(new DomainException(PRODUCT_INVALID_ID_FORMAT)),
                    ExceptionType.DOMAIN_VALIDATION
            );
        } catch (PersistenceException e) {
            throw new ApplicationException(UNABLE_TO_SEARCH_PRODUCT, List.of(e), ExceptionType.APPLICATION);
        }
    }
}
