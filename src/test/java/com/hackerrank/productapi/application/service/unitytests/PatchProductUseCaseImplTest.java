package com.hackerrank.productapi.application.service.unitytests;

import com.hackerrank.productapi.adapter.out.persistence.exception.PersistenceException;
import com.hackerrank.productapi.application.port.in.exception.ApplicationException;
import com.hackerrank.productapi.application.port.in.exception.ExceptionType;
import com.hackerrank.productapi.application.port.in.model.PatchProductCommand;
import com.hackerrank.productapi.application.port.in.model.ProductCommand;
import com.hackerrank.productapi.application.port.in.usecase.DetailProductUseCase;
import com.hackerrank.productapi.application.port.out.ProductRepository;
import com.hackerrank.productapi.application.service.PatchProductUseCaseImpl;
import com.hackerrank.productapi.application.validation.Validator;
import com.hackerrank.productapi.application.validation.product.BigDecimalParseValidator;
import com.hackerrank.productapi.application.validation.product.RatingParseValidator;
import com.hackerrank.productapi.domain.exception.DomainException;
import com.hackerrank.productapi.domain.model.Product;
import com.hackerrank.productapi.testdata.ProductTestData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import static com.hackerrank.productapi.domain.exception.DomainExceptionCode.PRODUCT_CREATION_ERROR;
import static com.hackerrank.productapi.domain.exception.DomainExceptionCode.PRODUCT_PATCH_ERROR;
import static com.hackerrank.productapi.testdata.ProductTestData.createProduct1WithId;
import static com.hackerrank.productapi.testdata.ProductTestData.createProductWithSpecialCharacters;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class PatchProductUseCaseImplTest {

    private DetailProductUseCase detailProductUseCase;
    private ProductRepository productRepository;
    private List<Validator<ProductCommand>> validators;
    private PatchProductUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        detailProductUseCase = mock(DetailProductUseCase.class);
        productRepository = mock(ProductRepository.class);
        validators = List.of(
                new RatingParseValidator(),
                new BigDecimalParseValidator()
        );
        useCase = new PatchProductUseCaseImpl(detailProductUseCase, productRepository, validators);
    }

    @Test
    @DisplayName("Should patch product successfully when input is valid")
    void shouldPatchProductSuccessfully() {
        // given
        Product existingProduct = ProductTestData.createProduct1();
        PatchProductCommand command = PatchProductCommand.builder()
                .name("Updated Name")
                .price("99.99")
                .build();

        when(detailProductUseCase.detailProduct(existingProduct.getId().toString())).thenReturn(existingProduct);
        when(productRepository.update(any())).thenReturn(true);
        // when
        Product result = useCase.patchProduct(existingProduct.getId().toString(), command);

        // then
        assertThat(result.getName()).isEqualTo("Updated Name");
        assertThat(result.getPrice()).isEqualTo(new BigDecimal("99.99"));
        assertThat(result.getId()).isEqualTo(existingProduct.getId());
        verify(productRepository).update(result);
    }

    @Test
    @DisplayName("Should throw ApplicationException(PRODUCT_CREATION_ERROR) when validation fails")
    void shouldThrowWhenDomainValidationFails() {
        // given
        PatchProductCommand command = PatchProductCommand.builder()
                .name("Invalid Product")
                .price("-99.99")
                .build();

        when(detailProductUseCase.detailProduct(anyString())).thenReturn(createProductWithSpecialCharacters());

        ApplicationException exception = assertThrows(
                ApplicationException.class,
                () -> useCase.patchProduct(UUID.randomUUID().toString(), command)
        );

        assertThat(exception.getMessage()).isEqualTo(PRODUCT_PATCH_ERROR);
        assertThat(exception.getType()).isEqualTo(ExceptionType.DOMAIN_VALIDATION);
    }

    @Test
    @DisplayName("Should throw ApplicationException(PRODUCT_CREATION_ERROR) when validation fails")
    void shouldThrowWhenValidationFails() {
        // given
        PatchProductCommand command = PatchProductCommand.builder()
                .name("Invalid Product")
                .price("fernando")
                .build();

        when(detailProductUseCase.detailProduct(anyString())).thenReturn(createProductWithSpecialCharacters());

        ApplicationException exception = assertThrows(
                ApplicationException.class,
                () -> useCase.patchProduct(UUID.randomUUID().toString(), command)
        );

        assertThat(exception.getMessage()).isEqualTo(PRODUCT_PATCH_ERROR);
        assertThat(exception.getType()).isEqualTo(ExceptionType.DOMAIN_VALIDATION);
        verifyNoInteractions(detailProductUseCase, productRepository);
    }

    @Test
    @DisplayName("Should throw ApplicationException(PRODUCT_PATCH_ERROR, DOMAIN) when DomainException occurs")
    void shouldThrowWhenDomainExceptionOccurs() {
        // given
        Product existing = ProductTestData.createProduct1();
        PatchProductCommand command = PatchProductCommand.builder()
                .name("InvalidName")
                .build();

        when(detailProductUseCase.detailProduct(existing.getId().toString())).thenReturn(existing);
        doThrow(new DomainException(PRODUCT_PATCH_ERROR, List.of())).when(productRepository).update(any());

        // when / then
        ApplicationException exception = assertThrows(
                ApplicationException.class,
                () -> useCase.patchProduct(existing.getId().toString(), command)
        );

        assertThat(exception.getMessage()).isEqualTo(PRODUCT_PATCH_ERROR);
        assertThat(exception.getType()).isEqualTo(ExceptionType.DOMAIN_VALIDATION);
        verify(productRepository).update(any());
    }

    @Test
    @DisplayName("Should throw ApplicationException(PRODUCT_PATCH_ERROR, APPLICATION) when PersistenceException occurs")
    void shouldThrowWhenPersistenceExceptionOccurs() {
        // given
        Product existing = ProductTestData.createProduct1();
        PatchProductCommand command = PatchProductCommand.builder()
                .description("Updated description")
                .build();

        when(detailProductUseCase.detailProduct(existing.getId().toString())).thenReturn(existing);
        doThrow(new PersistenceException("DB error")).when(productRepository).update(any());

        // when / then
        ApplicationException exception = assertThrows(
                ApplicationException.class,
                () -> useCase.patchProduct(existing.getId().toString(), command)
        );

        assertThat(exception.getMessage()).isEqualTo(PRODUCT_PATCH_ERROR);
        assertThat(exception.getType()).isEqualTo(ExceptionType.APPLICATION);
        verify(productRepository).update(any());
    }

    @Test
    @DisplayName("Should preserve unchanged fields when patch command omits them")
    void shouldPreserveUnchangedFields() {
        // given
        Product existingProduct = ProductTestData.createProduct1();
        PatchProductCommand command = PatchProductCommand.builder()
                .name("New name")
                .build(); // only 'name' is patched

        when(detailProductUseCase.detailProduct(existingProduct.getId().toString())).thenReturn(existingProduct);
        when(productRepository.update(any())).thenReturn(true);

        // when
        Product result = useCase.patchProduct(existingProduct.getId().toString(), command);

        // then
        assertThat(result.getName()).isEqualTo("New name");
        assertThat(result.getDescription()).isEqualTo(existingProduct.getDescription());
        assertThat(result.getPrice()).isEqualTo(existingProduct.getPrice());
        assertThat(result.getSpecifications()).isEqualTo(existingProduct.getSpecifications());
        verify(productRepository).update(result);
    }
}