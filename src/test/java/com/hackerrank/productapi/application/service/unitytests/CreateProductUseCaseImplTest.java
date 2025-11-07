package com.hackerrank.productapi.application.service.unitytests;

import com.hackerrank.productapi.application.port.in.CreateProductCommand;
import com.hackerrank.productapi.application.port.out.ProductRepository;
import com.hackerrank.productapi.application.service.CreateProductUseCaseImpl;
import com.hackerrank.productapi.domain.exception.DomainValidationException;
import com.hackerrank.productapi.domain.model.Product;
import com.hackerrank.productapi.domain.validation.product.NonNegativeValuesValidator;
import com.hackerrank.productapi.domain.validation.product.RatingLimitValidator;
import com.hackerrank.productapi.domain.validation.product.RequiredFieldsValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;
import java.util.UUID;

import static com.hackerrank.productapi.testdata.ProductTestData.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class CreateProductUseCaseImplTest {

    private ProductRepository productRepository;
    private CreateProductUseCaseImpl createProductUseCase;

    @BeforeEach
    void setUp() {
        productRepository = mock(ProductRepository.class);
        createProductUseCase = new CreateProductUseCaseImpl(
                productRepository,
                List.of(
                        new RequiredFieldsValidator(),
                        new RatingLimitValidator(),
                        new NonNegativeValuesValidator()
                )
        );
    }

    @Test
    @DisplayName("Should create product successfully with valid data")
    void shouldCreateProductSuccessfully() {
        // Arrange
        UUID expectedId = UUID.randomUUID();
        CreateProductCommand command = product_001_ok().build();

        when(productRepository.save(any(Product.class))).thenReturn(expectedId);

        // Act
        String result = createProductUseCase.createProduct(command);

        // Assert
        assertEquals(expectedId.toString(), result);
        verify(productRepository, times(1)).save(any(Product.class));

        ArgumentCaptor<Product> productCaptor = ArgumentCaptor.forClass(Product.class);
        verify(productRepository).save(productCaptor.capture());

        Product savedProduct = productCaptor.getValue();
        assertEquals(PRODUCT_NAME_1, savedProduct.getName());
        assertEquals(PRODUCT_DESCRIPTION_1, savedProduct.getDescription());
        assertEquals(PRODUCT_PRICE_1, savedProduct.getPrice());
        assertEquals(PRODUCT_IMAGE_URL_1, savedProduct.getImageUrl());
        assertEquals(PRODUCT_RATING_1, savedProduct.getRating());
    }

    @Test
    @DisplayName("Should fail when product name is null - RequiredFieldsValidator")
    void shouldFailWhenNameIsNull() {
        // Arrange
        CreateProductCommand command = product_001_ok()
                .name(null)
                .build();

        // Act & Assert
        DomainValidationException exception = assertThrows(
                DomainValidationException.class,
                () -> createProductUseCase.createProduct(command)
        );

        assertTrue(exception.getErrors().contains("Product name is required"));
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    @DisplayName("Should fail when product name is blank - RequiredFieldsValidator")
    void shouldFailWhenNameIsBlank() {
        // Arrange
        CreateProductCommand command = product_001_ok()
                .name(BLANK_STRING)
                .build();

        // Act & Assert
        DomainValidationException exception = assertThrows(
                DomainValidationException.class,
                () -> createProductUseCase.createProduct(command)
        );

        assertTrue(exception.getErrors().contains("Product name is required"));
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    @DisplayName("Should fail when product description is null - RequiredFieldsValidator")
    void shouldFailWhenDescriptionIsNull() {
        // Arrange
        CreateProductCommand command = product_001_ok()
                .description(null)
                .build();

        // Act & Assert
        DomainValidationException exception = assertThrows(
                DomainValidationException.class,
                () -> createProductUseCase.createProduct(command)
        );

        assertTrue(exception.getErrors().contains("Product description is required"));
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    @DisplayName("Should fail when product description is blank - RequiredFieldsValidator")
    void shouldFailWhenDescriptionIsBlank() {
        // Arrange
        CreateProductCommand command = product_001_ok()
                .description(BLANK_STRING)
                .build();

        // Act & Assert
        DomainValidationException exception = assertThrows(
                DomainValidationException.class,
                () -> createProductUseCase.createProduct(command)
        );

        assertTrue(exception.getErrors().contains("Product description is required"));
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    @DisplayName("Should fail when product price is null - RequiredFieldsValidator")
    void shouldFailWhenPriceIsNull() {
        // Arrange
        CreateProductCommand command = product_001_ok()
                .price(null)
                .build();

        // Act & Assert
        DomainValidationException exception = assertThrows(
                DomainValidationException.class,
                () -> createProductUseCase.createProduct(command)
        );

        assertTrue(exception.getErrors().contains("Product price is required"));
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    @DisplayName("Should fail when rating exceeds 5.0 - RatingLimitValidator")
    void shouldFailWhenRatingExceedsLimit() {
        // Arrange
        CreateProductCommand command = product_001_ok()
                .rating(RATING_ABOVE_LIMIT)
                .build();

        // Act & Assert
        DomainValidationException exception = assertThrows(
                DomainValidationException.class,
                () -> createProductUseCase.createProduct(command)
        );

        assertTrue(exception.getErrors().contains("Rating must be between 0.0 and 5.0"));
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    @DisplayName("Should succeed when rating is exactly 5.0 - RatingLimitValidator")
    void shouldSucceedWhenRatingIsExactly5() {
        // Arrange
        UUID expectedId = UUID.randomUUID();
        CreateProductCommand command = product_001_ok()
                .rating(RATING_AT_LIMIT)
                .build();

        when(productRepository.save(any(Product.class))).thenReturn(expectedId);

        // Act
        String result = createProductUseCase.createProduct(command);

        // Assert
        assertNotNull(result);
        assertEquals(expectedId.toString(), result);
        verify(productRepository, times(1)).save(any(Product.class));
    }

    @Test
    @DisplayName("Should fail when price is negative - NonNegativeValuesValidator")
    void shouldFailWhenPriceIsNegative() {
        // Arrange
        CreateProductCommand command = product_001_ok()
                .price(NEGATIVE_PRICE)
                .build();

        // Act & Assert
        DomainValidationException exception = assertThrows(
                DomainValidationException.class,
                () -> createProductUseCase.createProduct(command)
        );

        assertTrue(exception.getErrors().contains("Price cannot be negative"));
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    @DisplayName("Should fail when rating is negative - NonNegativeValuesValidator")
    void shouldFailWhenRatingIsNegative() {
        // Arrange
        CreateProductCommand command = product_001_ok()
                .rating(NEGATIVE_RATING)
                .build();

        // Act & Assert
        DomainValidationException exception = assertThrows(
                DomainValidationException.class,
                () -> createProductUseCase.createProduct(command)
        );

        assertTrue(exception.getErrors().contains("Rating cannot be negative"));
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    @DisplayName("Should succeed when price is zero - NonNegativeValuesValidator")
    void shouldSucceedWhenPriceIsZero() {
        // Arrange
        UUID expectedId = UUID.randomUUID();
        CreateProductCommand command = product_001_ok()
                .price(ZERO_PRICE)
                .build();

        when(productRepository.save(any(Product.class))).thenReturn(expectedId);

        // Act
        String result = createProductUseCase.createProduct(command);

        // Assert
        assertNotNull(result);
        assertEquals(expectedId.toString(), result);
        verify(productRepository, times(1)).save(any(Product.class));
    }

    @Test
    @DisplayName("Should succeed when rating is zero - NonNegativeValuesValidator")
    void shouldSucceedWhenRatingIsZero() {
        // Arrange
        UUID expectedId = UUID.randomUUID();
        CreateProductCommand command = product_001_ok()
                .rating(ZERO_RATING)
                .build();

        when(productRepository.save(any(Product.class))).thenReturn(expectedId);

        // Act
        String result = createProductUseCase.createProduct(command);

        // Assert
        assertNotNull(result);
        assertEquals(expectedId.toString(), result);
        verify(productRepository, times(1)).save(any(Product.class));
    }

    @Test
    @DisplayName("Should accumulate multiple validation errors")
    void shouldAccumulateMultipleValidationErrors() {
        // Arrange
        CreateProductCommand command = product_001_ok()
                .name(null)
                .description(EMPTY_STRING)
                .price(NEGATIVE_PRICE)
                .rating(NEGATIVE_RATING)
                .build();

        // Act & Assert
        DomainValidationException exception = assertThrows(
                DomainValidationException.class,
                () -> createProductUseCase.createProduct(command)
        );

        List<String> errors = exception.getErrors();
        assertTrue(errors.contains("Product name is required"));
        assertTrue(errors.contains("Product description is required"));
        assertTrue(errors.contains("Price cannot be negative"));
        assertTrue(errors.contains("Rating cannot be negative"));
        assertEquals(4, errors.size());
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    @DisplayName("Should create product with null imageUrl and empty specifications")
    void shouldCreateProductWithNullOptionalFields() {
        // Arrange
        UUID expectedId = UUID.randomUUID();
        CreateProductCommand command = product_001_ok()
                .imageUrl(null)
                .specifications(null)
                .build();

        when(productRepository.save(any(Product.class))).thenReturn(expectedId);

        // Act
        String result = createProductUseCase.createProduct(command);

        // Assert
        assertEquals(expectedId.toString(), result);
        verify(productRepository, times(1)).save(any(Product.class));
    }
}