package com.hackerrank.productapi.application.port.in.exception;

import lombok.Getter;

import java.util.ArrayList;
import java.util.List;

@Getter
public class ApplicationException extends RuntimeException{
    List<RuntimeException> errors = new ArrayList<>();
    String value;

    public ApplicationException(String code) {
        super(code);
    }

    public ApplicationException(String code, List<? extends RuntimeException> errors) {
        super(code);
        this.errors.addAll(errors);
    }

    public ApplicationException(String code, List<? extends RuntimeException> errors, String value) {
        super(code);
        this.errors.addAll(errors);
        this.value = value;
    }

}
