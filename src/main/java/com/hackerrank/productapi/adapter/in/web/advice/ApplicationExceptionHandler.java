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

@RestControllerAdvice
public class ApplicationExceptionHandler {

    @ExceptionHandler(ApplicationException.class)
    public ResponseEntity<ApiError> handleApplicationException(ApplicationException ex, HttpServletRequest request) {
        HttpStatus status = ExceptionType.DOMAIN.equals(ex.getType()) ? HttpStatus.BAD_REQUEST : HttpStatus.INTERNAL_SERVER_ERROR;

        ApiError error = ApiError.builder()
                .status(status.value())
                .error(ErrorCodeMessage.TITLES.get(ex.getMessage()))
                .messages(ex.getErrors().stream()
                        .map(e -> ErrorCodeMessage.USER_FRIENDLY_MESSAGES.get(e.getMessage()))
                        .toList()
                )
                .path(request.getRequestURI())
                .timestamp(Instant.now())
                .build();

        return ResponseEntity.badRequest().body(error);
    }
}
