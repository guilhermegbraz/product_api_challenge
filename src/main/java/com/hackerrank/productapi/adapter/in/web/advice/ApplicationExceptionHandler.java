package com.hackerrank.productapi.adapter.in.web.advice;

import com.hackerrank.productapi.adapter.in.web.dto.ApiError;
import com.hackerrank.productapi.adapter.in.web.dto.ErrorCodeMessage;
import com.hackerrank.productapi.adapter.out.persistence.exception.PersistenceException;
import com.hackerrank.productapi.application.port.in.exception.ApplicationException;
import com.hackerrank.productapi.application.port.in.exception.ExceptionType;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.support.DefaultMessageSourceResolvable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Global exception handler responsible for converting internal exceptions
 * into consistent and meaningful HTTP responses.
 *
 * <p>Each exception type is mapped to an appropriate {@link HttpStatus}
 * and a structured {@link ApiError} response for client consumption.</p>
 */
@Slf4j
@RestControllerAdvice
public class ApplicationExceptionHandler {

    private final Map<ExceptionType, HttpStatus> exceptionTypeToStatus = Map.of(
            ExceptionType.DOMAIN_VALIDATION, HttpStatus.BAD_REQUEST,
            ExceptionType.APPLICATION, HttpStatus.INTERNAL_SERVER_ERROR,
            ExceptionType.RESOURCE_NOT_FOUND, HttpStatus.NOT_FOUND
    );

    /**
     * Handles domain or application-level exceptions raised by business logic.
     */
    @ExceptionHandler(ApplicationException.class)
    public ResponseEntity<ApiError> handleApplicationException(ApplicationException ex, HttpServletRequest request) {
        HttpStatus status = exceptionTypeToStatus.getOrDefault(ex.getType(), HttpStatus.INTERNAL_SERVER_ERROR);

        log.warn("ApplicationException caught: {} - Type: {} - Path: {}", ex.getMessage(), ex.getType(), request.getRequestURI());

        ApiError error = ApiError.builder()
                .status(status.value())
                .error(safeFormat(ErrorCodeMessage.TITLES.get(ex.getMessage()), ex.getValue()))
                .messages(Optional.ofNullable(ex.getErrors()).orElse(List.of()).stream()
                        .map(e -> safeFormat(ErrorCodeMessage.USER_FRIENDLY_MESSAGES.get(e.getMessage()), ex.getValue()))
                        .toList()
                )
                .path(request.getRequestURI())
                .timestamp(Instant.now())
                .build();

        return ResponseEntity.status(status).body(error);
    }

    /**
     * Handles persistence layer exceptions (e.g., database connectivity or constraint violations).
     */
    @ExceptionHandler(PersistenceException.class)
    public ResponseEntity<ApiError> handlePersistenceException(PersistenceException ex, HttpServletRequest request) {
        log.error("PersistenceException caught: {} - Path: {}", ex.getMessage(), request.getRequestURI(), ex);

        ApiError error = ApiError.builder()
                .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
                .error(ErrorCodeMessage.TITLES.getOrDefault(ex.getMessage(), "Database operation failed"))
                .path(request.getRequestURI())
                .timestamp(Instant.now())
                .build();

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }

    /**
     * Handles validation errors raised by Spring's automatic request validation (e.g., @Valid).
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidationErrors(MethodArgumentNotValidException ex, HttpServletRequest request) {
        Map<String, String> fieldErrors = ex.getBindingResult().getFieldErrors().stream()
                .collect(Collectors.toMap(FieldError::getField, DefaultMessageSourceResolvable::getDefaultMessage));

        log.debug("Validation failed for request at {}: {}", request.getRequestURI(), fieldErrors);

        ApiError error = ApiError.builder()
                .status(HttpStatus.BAD_REQUEST.value())
                .error("Validation failed")
                .messages(List.of("One or more fields contain invalid values"))
                .fieldErrors(fieldErrors)
                .path(request.getRequestURI())
                .timestamp(Instant.now())
                .build();

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }

    /**
     * Handles unexpected and uncaught exceptions, ensuring a safe fallback response.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleException(Exception ex, HttpServletRequest request) {
        log.error("Unexpected exception caught at {}: {}", request.getRequestURI(), ex.getMessage(), ex);

        ApiError error = ApiError.builder()
                .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
                .error("An unexpected error has occurred")
                .path(request.getRequestURI())
                .timestamp(Instant.now())
                .build();

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }

    /**
     * Safely formats string templates with arguments, avoiding exceptions if formatting fails.
     */
    private static String safeFormat(String template, Object... args) {
        if (template == null) {
            return null;
        }
        long placeholders = template.chars().filter(c -> c == '%').count();
        if (placeholders == 0 || args == null || args.length == 0) {
            return template;
        }
        try {
            return String.format(template, args);
        } catch (Exception e) {
            return template;
        }
    }
}
