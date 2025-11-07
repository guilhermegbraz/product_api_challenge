package com.hackerrank.productapi.domain.exception;

import java.util.List;

public class DomainValidationException extends RuntimeException {
    private final List<String> errors;

    public DomainValidationException(List<String> errors) {
        super("Validation errors: " + String.join(", ", errors));
        this.errors = errors;
    }

    public List<String> getErrors() {
        return errors;
    }
}
