package com.hackerrank.productapi.application.service;

import com.hackerrank.productapi.adapter.out.persistence.exception.PersistenceException;
import com.hackerrank.productapi.application.port.in.exception.ApplicationException;
import com.hackerrank.productapi.application.port.in.exception.ExceptionType;
import com.hackerrank.productapi.application.port.in.model.GeneralComparison;
import com.hackerrank.productapi.application.port.in.model.ProductComparisonResponse;
import com.hackerrank.productapi.application.port.out.ProductRepository;
import com.hackerrank.productapi.domain.exception.DomainException;
import com.hackerrank.productapi.domain.model.Product;
import com.hackerrank.productapi.testdata.ProductTestData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static com.hackerrank.productapi.application.port.in.exception.ApplicationExceptionCode.UNABLE_TO_COMPARE_PRODUCTS;
import static com.hackerrank.productapi.testdata.ProductTestData.createProductCmdProduct_001_ok;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class CompareProductsUseCaseImplTest {

    private ProductRepository productRepository;
    private CompareProductsUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        productRepository = mock(ProductRepository.class);
        useCase = new CompareProductsUseCaseImpl(productRepository);
    }

    @Test
    @DisplayName("Should throw when trying to compare less than two products")
    void shouldThrowWhenLessThanTwoProducts() {
        // given
        List<String> ids = List.of(UUID.randomUUID().toString());

        // when / then
        ApplicationException exception = assertThrows(
                ApplicationException.class,
                () -> useCase.compareProducts(ids)
        );

        assertThat(exception.getMessage()).isEqualTo(UNABLE_TO_COMPARE_PRODUCTS);
        assertThat(exception.getType()).isEqualTo(ExceptionType.DOMAIN_VALIDATION);
        verifyNoInteractions(productRepository);
    }

    @Test
    @DisplayName("Should return comparison response when given valid product IDs")
    void shouldReturnComparisonResponseWhenValidIds() {
        // given
        Product product1 = ProductTestData.createProduct1();
        Product product2 = ProductTestData.createProduct2();

        List<String> ids = List.of(product1.getId().toString(), product2.getId().toString());
        when(productRepository.findByIds(anyList())).thenReturn(List.of(product1, product2));

        // when
        ProductComparisonResponse response = useCase.compareProducts(ids);

        // then
        assertThat(response).isNotNull();
        assertThat(response.comparedProducts()).hasSize(2);
        assertThat(response.attributesComparison()).isInstanceOf(GeneralComparison.class);
        assertThat(response.specificationsComparison()).isInstanceOf(GeneralComparison.class);

        assertThat(response.attributesComparison().attributesCompared())
                .contains("name", "price", "rating", "description");

        assertThat(response.attributesComparison().items())
                .allSatisfy(item -> assertThat(item.values()).hasSize(2));

        verify(productRepository).findByIds(anyList());
    }

    @Test
    @DisplayName("Should throw ApplicationException(DOMAIN_VALIDATION) when DomainException occurs")
    void shouldThrowWhenDomainExceptionOccurs() {
        // given
        List<String> ids = List.of(UUID.randomUUID().toString(), UUID.randomUUID().toString());
        when(productRepository.findByIds(anyList())).thenThrow(new DomainException("Invalid data"));

        // when / then
        ApplicationException exception = assertThrows(
                ApplicationException.class,
                () -> useCase.compareProducts(ids)
        );

        assertThat(exception.getMessage()).isEqualTo(UNABLE_TO_COMPARE_PRODUCTS);
        assertThat(exception.getType()).isEqualTo(ExceptionType.DOMAIN_VALIDATION);
        verify(productRepository).findByIds(anyList());
    }

    @Test
    @DisplayName("Should throw ApplicationException(APPLICATION) when PersistenceException occurs")
    void shouldThrowWhenPersistenceExceptionOccurs() {
        // given
        List<String> ids = List.of(UUID.randomUUID().toString(), UUID.randomUUID().toString());
        when(productRepository.findByIds(anyList())).thenThrow(new PersistenceException("Database error"));

        // when / then
        ApplicationException exception = assertThrows(
                ApplicationException.class,
                () -> useCase.compareProducts(ids)
        );

        assertThat(exception.getMessage()).isEqualTo(UNABLE_TO_COMPARE_PRODUCTS);
        assertThat(exception.getType()).isEqualTo(ExceptionType.APPLICATION);
        verify(productRepository).findByIds(anyList());
    }

    @Test
    @DisplayName("Should build specification comparison with all keys present across products")
    void shouldBuildSpecificationsComparisonCorrectly() {
        // given
        Product product1 = Product.createWithId(
                UUID.randomUUID(),
                "Phone A",
                "Basic phone",
                new BigDecimal("500.00"),
                "imageA.png",
                4.2f,
                Map.of("color", "black", "memory", "64GB")
        );

        Product product2 = Product.createWithId(
                UUID.randomUUID(),
                "Phone B",
                "Pro phone",
                new BigDecimal("1000.00"),
                "imageB.png",
                4.8f,
                Map.of("color", "silver", "camera", "48MP")
        );

        List<String> ids = List.of(product1.getId().toString(), product2.getId().toString());
        when(productRepository.findByIds(anyList())).thenReturn(List.of(product1, product2));

        // when
        ProductComparisonResponse response = useCase.compareProducts(ids);

        // then
        assertThat(response.specificationsComparison().attributesCompared())
                .containsExactlyInAnyOrder("camera", "color", "memory");

        assertThat(response.specificationsComparison().items())
                .allSatisfy(item -> assertThat(item.values()).hasSize(2));

        verify(productRepository).findByIds(anyList());
    }

    @Test
    @DisplayName("Should handle null specifications gracefully without throwing exceptions")
    void shouldHandleNullSpecificationsGracefully() {
        Product product1 = Product.createWithId(
                UUID.randomUUID(),
                "Phone X",
                "Standard phone",
                new BigDecimal("700.00"),
                "imageX.png",
                4.5f,
                null
        );

        Product product2 = Product.createWithId(
                UUID.randomUUID(),
                "Phone Y",
                "Advanced phone",
                new BigDecimal("900.00"),
                "imageY.png",
                4.9f,
                Map.of("battery", "5000mAh", "color", "blue")
        );

        List<String> ids = List.of(product1.getId().toString(), product2.getId().toString());
        when(productRepository.findByIds(anyList())).thenReturn(List.of(product1, product2));

        // when
        ProductComparisonResponse response = useCase.compareProducts(ids);

        // then
        assertThat(response.specificationsComparison().attributesCompared())
                .containsExactlyInAnyOrder("battery", "color");

        assertThat(response.specificationsComparison().items())
                .allSatisfy(item -> assertThat(item.values()).hasSize(2));

        verify(productRepository).findByIds(anyList());
    }
}
