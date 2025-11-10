package com.hackerrank.productapi.application.service.unitytests;

import com.hackerrank.productapi.application.port.in.exception.ApplicationException;
import com.hackerrank.productapi.application.port.out.ProductRepository;
import com.hackerrank.productapi.application.service.DetailProductUseCaseImpl;
import com.hackerrank.productapi.domain.model.Product;
import com.hackerrank.productapi.testdata.ProductTestData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static com.hackerrank.productapi.application.port.in.exception.ApplicationExceptionCode.PRODUCT_NOT_FOUND;
import static com.hackerrank.productapi.application.port.in.exception.ApplicationExceptionCode.UNABLE_TO_SEARCH_PRODUCT;
import static com.hackerrank.productapi.application.port.in.exception.ExceptionType.DOMAIN_VALIDATION;
import static com.hackerrank.productapi.application.port.in.exception.ExceptionType.RESOURCE_NOT_FOUND;
import static com.hackerrank.productapi.domain.exception.DomainExceptionCode.PRODUCT_INVALID_ID_FORMAT;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class DetailProductUseCaseImplTest {

    private ProductRepository productRepository;
    private DetailProductUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        productRepository = mock(ProductRepository.class);
        useCase = new DetailProductUseCaseImpl(productRepository);
    }

    @Test
    @DisplayName("Should return product when ID is valid and exists")
    void shouldReturnProductWhenIdIsValidAndExists() {
        // given
        Product expectedProduct = ProductTestData.createProduct1();
        UUID id = expectedProduct.getId();

        when(productRepository.findById(id)).thenReturn(Optional.of(expectedProduct));

        // when
        Product result = useCase.detailProduct(id.toString());

        // then
        assertThat(result).usingRecursiveComparison().isEqualTo(expectedProduct);
        verify(productRepository).findById(id);
    }

    @Test
    @DisplayName("Should throw ApplicationException(PRODUCT_NOT_FOUND) when product does not exist")
    void shouldThrowWhenProductNotFound() {
        // given
        UUID id = UUID.randomUUID();
        when(productRepository.findById(id)).thenReturn(Optional.empty());

        // when / then
        ApplicationException exception = assertThrows(
                ApplicationException.class,
                () -> useCase.detailProduct(id.toString())
        );

        // then
        assertThat(exception.getMessage()).isEqualTo(PRODUCT_NOT_FOUND);
        assertThat(exception.getType()).isEqualTo(RESOURCE_NOT_FOUND);

        verify(productRepository).findById(id);
    }

    @Test
    @DisplayName("Should throw ApplicationException(UNABLE_TO_SEARCH_PRODUCT) when ID format is invalid")
    void shouldThrowWhenIdFormatIsInvalid() {
        // given
        String invalidId = "1234-INVALID-ID";

        // when / then
        ApplicationException exception = assertThrows(
                ApplicationException.class,
                () -> useCase.detailProduct(invalidId)
        );

        // then
        assertThat(exception.getMessage()).isEqualTo(UNABLE_TO_SEARCH_PRODUCT);
        assertThat(exception.getType()).isEqualTo(DOMAIN_VALIDATION);

        List<RuntimeException> domainErrors = (List<RuntimeException>) exception.getErrors();
        assertThat(domainErrors)
                .hasSize(1)
                .first()
                .extracting(Throwable::getMessage)
                .isEqualTo(PRODUCT_INVALID_ID_FORMAT);

        verifyNoInteractions(productRepository);
    }

}