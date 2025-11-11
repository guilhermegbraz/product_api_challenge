package com.hackerrank.productapi.application.service.unitytests;

import com.hackerrank.productapi.adapter.out.persistence.exception.PersistenceException;
import com.hackerrank.productapi.application.port.in.exception.ApplicationException;
import com.hackerrank.productapi.application.port.in.exception.ExceptionType;
import com.hackerrank.productapi.application.port.out.ProductRepository;
import com.hackerrank.productapi.application.service.DeleteProductUseCaseImpl;
import com.hackerrank.productapi.domain.exception.DomainException;
import com.hackerrank.productapi.domain.utils.ProductUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Objects;
import java.util.UUID;

import static com.hackerrank.productapi.application.port.in.exception.ApplicationExceptionCode.*;
import static com.hackerrank.productapi.domain.exception.DomainExceptionCode.PRODUCT_INVALID_ID_FORMAT;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class DeleteProductUseCaseImplTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private DeleteProductUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void shouldDeleteProductSuccessfully() {
        // given
        UUID productId = UUID.randomUUID();
        when(productRepository.delete(productId)).thenReturn(true);

        // when
        useCase.deleteProduct(productId.toString());

        // then
        verify(productRepository).delete(productId);
        verifyNoMoreInteractions(productRepository);
    }

    @Test
    void shouldThrowApplicationExceptionWhenProductNotFound() {
        // given
        UUID productId = UUID.randomUUID();
        when(productRepository.delete(productId)).thenReturn(false);

        // when
        ApplicationException exception = assertThrows(
                ApplicationException.class,
                () -> useCase.deleteProduct(productId.toString())
        );

        // then
        assertEquals(UNABLE_TO_DELETE_PRODUCT, exception.getMessage());
        assertEquals(ExceptionType.RESOURCE_NOT_FOUND, exception.getType());
        assertTrue(
                exception.getErrors().stream()
                        .anyMatch(cause -> cause instanceof ApplicationException
                                && (PRODUCT_NOT_FOUND.equals(cause.getMessage()))
                        )
        );

        verify(productRepository).delete(productId);
    }

    @Test
    void shouldThrowApplicationExceptionWhenInvalidProductId() {
        // given
        String invalidId = "invalid-uuid";
        try (var mocked = mockStatic(ProductUtils.class)) {
            mocked.when(() -> ProductUtils.parseProductId(invalidId))
                    .thenThrow(new DomainException(PRODUCT_INVALID_ID_FORMAT));

            // when
            ApplicationException exception = assertThrows(
                    ApplicationException.class,
                    () -> useCase.deleteProduct(invalidId)
            );

            // then
            assertEquals(UNABLE_TO_DELETE_PRODUCT, exception.getMessage());
            assertEquals(ExceptionType.DOMAIN_VALIDATION, exception.getType());
            assertTrue(
                    exception.getErrors().stream()
                            .anyMatch(cause -> cause instanceof DomainException
                                    && Objects.equals((cause).getMessage(), PRODUCT_INVALID_ID_FORMAT))
            );

            verifyNoInteractions(productRepository);
        }
    }

    @Test
    void shouldThrowApplicationExceptionWhenPersistenceErrorOccurs() {
        // given
        UUID productId = UUID.randomUUID();
        when(productRepository.delete(productId)).thenThrow(new PersistenceException("db down"));

        try (var mocked = mockStatic(ProductUtils.class)) {
            mocked.when(() -> ProductUtils.parseProductId(productId.toString()))
                    .thenReturn(productId);

            // when
            ApplicationException exception = assertThrows(
                    ApplicationException.class,
                    () -> useCase.deleteProduct(productId.toString())
            );

            // then
            assertEquals(UNABLE_TO_DELETE_PRODUCT, exception.getMessage());
            assertEquals(ExceptionType.APPLICATION, exception.getType());
            assertTrue(
                    exception.getErrors().stream()
                            .anyMatch(cause -> cause instanceof PersistenceException)
            );

            verify(productRepository).delete(productId);
        }
    }
}
