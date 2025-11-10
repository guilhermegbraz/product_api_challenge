package com.hackerrank.productapi.application.service.unitytests;

import com.hackerrank.productapi.application.port.in.model.CreateProductCommand;
import com.hackerrank.productapi.application.port.in.exception.ApplicationException;
import com.hackerrank.productapi.application.port.out.ProductRepository;
import com.hackerrank.productapi.application.service.CreateProductUseCaseImpl;
import com.hackerrank.productapi.domain.model.Product;
import com.hackerrank.productapi.application.validation.product.BigDecimalParseValidator;
import com.hackerrank.productapi.application.validation.product.RatingParseValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;
import java.util.UUID;

import static com.hackerrank.productapi.domain.exception.DomainExceptionCode.*;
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
                        new RatingParseValidator(),
                        new BigDecimalParseValidator()
                )
        );
    }

    @Test
    @DisplayName("Should create product successfully with valid data")
    void shouldCreateProductSuccessfully() {
        // Arrange
        UUID expectedId = UUID.randomUUID();
        CreateProductCommand command = (CreateProductCommand) createProductCmdProduct_001_ok().build();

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
        assertEquals(PRODUCT_PRICE_1, savedProduct.getPrice().toString());
        assertEquals(PRODUCT_IMAGE_URL_1, savedProduct.getImageUrl());
        assertEquals(PRODUCT_RATING_1, savedProduct.getRating().toString());
    }

    @Test
    @DisplayName("Should fail when product name is null - RequiredFieldsValidator")
    void shouldFailWhenNameIsNull() {
        // Arrange
        CreateProductCommand command = (CreateProductCommand) createProductCmdProduct_001_ok()
                .name(null)
                .build();

        // Act & Assert
        ApplicationException exception = assertThrows(
                ApplicationException.class,
                () -> createProductUseCase.createProduct(command)
        );

        assertTrue(exception.getErrors().stream().map(Throwable::getMessage).toList().contains(PRODUCT_NAME_REQUIRED));
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    @DisplayName("Should fail when product name is blank - RequiredFieldsValidator")
    void shouldFailWhenNameIsBlank() {
        // Arrange
        CreateProductCommand command = (CreateProductCommand) createProductCmdProduct_001_ok()
                .name(BLANK_STRING)
                .build();

        // Act & Assert
        ApplicationException exception = assertThrows(
                ApplicationException.class,
                () -> createProductUseCase.createProduct(command)
        );

        assertTrue(exception.getErrors().stream().map(Throwable::getMessage).toList().contains(PRODUCT_NAME_REQUIRED));
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    @DisplayName("Should fail when product description is null - RequiredFieldsValidator")
    void shouldFailWhenDescriptionIsNull() {
        // Arrange
        CreateProductCommand command = (CreateProductCommand) createProductCmdProduct_001_ok()
                .description(null)
                .build();

        // Act & Assert
        ApplicationException exception = assertThrows(
                ApplicationException.class,
                () -> createProductUseCase.createProduct(command)
        );

        assertTrue(exception.getErrors().stream().map(Throwable::getMessage).toList().contains(PRODUCT_DESCRIPTION_REQUIRED));
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    @DisplayName("Should fail when product description is blank - RequiredFieldsValidator")
    void shouldFailWhenDescriptionIsBlank() {
        // Arrange
        CreateProductCommand command = (CreateProductCommand) (CreateProductCommand) createProductCmdProduct_001_ok()
                .description(BLANK_STRING)
                .build();

        // Act & Assert
        ApplicationException exception = assertThrows(
                ApplicationException.class,
                () -> createProductUseCase.createProduct(command)
        );

        assertTrue(exception.getErrors().stream().map(Throwable::getMessage).toList().contains(PRODUCT_DESCRIPTION_REQUIRED));
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    @DisplayName("Should fail when product price is null - RequiredFieldsValidator")
    void shouldFailWhenPriceIsNull() {
        // Arrange
        CreateProductCommand command = (CreateProductCommand) createProductCmdProduct_001_ok()
                .price(null)
                .build();

        // Act & Assert
        ApplicationException exception = assertThrows(
                ApplicationException.class,
                () -> createProductUseCase.createProduct(command)
        );

        assertTrue(exception.getErrors().stream().map(Throwable::getMessage).toList().contains(PRODUCT_PRICE_REQUIRED));
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    @DisplayName("Should fail when rating exceeds 5.0 - RatingLimitValidator")
    void shouldFailWhenRatingExceedsLimit() {
        // Arrange
        CreateProductCommand command = (CreateProductCommand) createProductCmdProduct_001_ok()
                .rating(RATING_ABOVE_LIMIT)
                .build();

        // Act & Assert
        ApplicationException exception = assertThrows(
                ApplicationException.class,
                () -> createProductUseCase.createProduct(command)
        );

        assertTrue(exception.getErrors().stream().map(Throwable::getMessage).toList().contains(PRODUCT_RATING_LIMIT));
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    @DisplayName("Should succeed when rating is exactly 5.0 - RatingLimitValidator")
    void shouldSucceedWhenRatingIsExactly5() {
        // Arrange
        UUID expectedId = UUID.randomUUID();
        CreateProductCommand command = (CreateProductCommand) createProductCmdProduct_001_ok()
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
        CreateProductCommand command = (CreateProductCommand) createProductCmdProduct_001_ok()
                .price(NEGATIVE_PRICE)
                .build();

        // Act & Assert
        ApplicationException exception = assertThrows(
                ApplicationException.class,
                () -> createProductUseCase.createProduct(command)
        );

        assertTrue(exception.getErrors().stream().map(Throwable::getMessage).toList().contains(PRODUCT_PRICE_NEGATIVE_ERROR));
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    @DisplayName("Should fail when rating is negative - NonNegativeValuesValidator")
    void shouldFailWhenRatingIsNegative() {
        // Arrange
        CreateProductCommand command = (CreateProductCommand) createProductCmdProduct_001_ok()
                .rating(NEGATIVE_RATING)
                .build();

        // Act & Assert
        ApplicationException exception = assertThrows(
                ApplicationException.class,
                () -> createProductUseCase.createProduct(command)
        );

        assertTrue(exception.getErrors().stream().map(Throwable::getMessage).toList().contains(PRODUCT_RATING_NEGATIVE_ERROR));
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    @DisplayName("Should succeed when price is zero - NonNegativeValuesValidator")
    void shouldSucceedWhenPriceIsZero() {
        // Arrange
        UUID expectedId = UUID.randomUUID();
        CreateProductCommand command = (CreateProductCommand) createProductCmdProduct_001_ok()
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
        CreateProductCommand command = (CreateProductCommand) createProductCmdProduct_001_ok()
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
        CreateProductCommand command = (CreateProductCommand) createProductCmdProduct_001_ok()
                .name(null)
                .description(EMPTY_STRING)
                .price(NEGATIVE_PRICE)
                .rating(NEGATIVE_RATING)
                .build();

        // Act & Assert
        ApplicationException exception = assertThrows(
                ApplicationException.class,
                () -> createProductUseCase.createProduct(command)
        );

        List<String> errors = exception.getErrors().stream().map(Throwable::getMessage).toList();
        assertTrue(errors.contains(PRODUCT_NAME_REQUIRED));
        assertTrue(errors.contains(PRODUCT_DESCRIPTION_REQUIRED));
        assertTrue(errors.contains(PRODUCT_PRICE_NEGATIVE_ERROR));
        assertTrue(errors.contains(PRODUCT_RATING_NEGATIVE_ERROR));
        assertEquals(4, errors.size());
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    @DisplayName("Should create product with null imageUrl and empty specifications")
    void shouldCreateProductWithNullOptionalFields() {
        // Arrange
        UUID expectedId = UUID.randomUUID();
        CreateProductCommand command = (CreateProductCommand) createProductCmdProduct_001_ok()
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