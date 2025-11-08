package com.hackerrank.productapi.adapter.in.web.advice;

import com.hackerrank.productapi.adapter.in.web.dto.ApiError;
import com.hackerrank.productapi.application.port.in.exception.ApplicationException;
import com.hackerrank.productapi.application.port.in.exception.ExceptionType;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestControllerAdvice
public class ApplicationExceptionHandler {
    Map<ExceptionType, HttpStatus> exceptionTypeToStatus = Map.of(
            ExceptionType.DOMAIN_VALIDATION, HttpStatus.BAD_REQUEST,
            ExceptionType.APPLICATION, HttpStatus.INTERNAL_SERVER_ERROR,
            ExceptionType.RESOURCE_NOT_FOUND, HttpStatus.NOT_FOUND
    );

    @ExceptionHandler(ApplicationException.class)
    public ResponseEntity<ApiError> handleApplicationException(ApplicationException ex, HttpServletRequest request) {

        ApiError error = ApiError.builder()
                .status(exceptionTypeToStatus.get(ex.getType()).value())
                .error(safeFormat(ErrorCodeMessage.TITLES.get(ex.getMessage()), ex.getValue()))
                .messages(Optional.ofNullable(ex.getErrors()).orElse(List.of()).stream()
                        .map(e ->
                                safeFormat(ErrorCodeMessage.USER_FRIENDLY_MESSAGES.get(e.getMessage()), ex.getValue())
                        )
                        .toList()
                )
                .path(request.getRequestURI())
                .timestamp(Instant.now())
                .build();

        return ResponseEntity.badRequest().body(error);
    }

    private static String safeFormat(String template, Object... args) {
        if (template == null) {
            return null;
        }
        long placeholders = template.chars()
                .filter(c -> c == '%')
                .count();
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
