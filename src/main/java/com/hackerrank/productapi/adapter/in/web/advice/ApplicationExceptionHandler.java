package com.hackerrank.productapi.adapter.in.web.advice;

import com.hackerrank.productapi.adapter.in.web.dto.ApiError;
import com.hackerrank.productapi.application.port.in.exception.ApplicationException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApplicationExceptionHandler {

    @ExceptionHandler(ApplicationException.class)
    public ResponseEntity<ApiError> handleApplicationException(ApplicationException ex, HttpServletRequest request) {

        ApiError error = ApiError.builder()
                .status(HttpStatus.BAD_REQUEST.value())
                .error(ErrorCodeMessage.TITLES.get(ex.getMessage()))
                .messages(
                        ex.getErrors().stream()
                                .map(e -> ErrorCodeMessage.USER_FRIENDLY_MESSAGES.get(e.getMessage()))
                                .toList()
                )
                .path(request.getRequestURI())
                .build();

        return ResponseEntity.badRequest().body(error);
    }
}
