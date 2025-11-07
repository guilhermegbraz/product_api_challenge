package com.hackerrank.productapi.domain.exception;

import lombok.Getter;

import java.util.List;

@Getter
public class DomainException extends RuntimeException {
    List<DomainException> errors;

    public DomainException(String code) {
        super(code);
    }

    public DomainException(String code, List<DomainException> errors) {
        super(code);
        this.errors = errors;
    }

}
