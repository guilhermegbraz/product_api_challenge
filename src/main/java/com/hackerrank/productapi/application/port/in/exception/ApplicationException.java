package com.hackerrank.productapi.application.port.in.exception;

import lombok.Getter;

import java.util.ArrayList;
import java.util.List;

@Getter
public class ApplicationException extends RuntimeException{
    List<RuntimeException> errors = new ArrayList<>();
    String value;
    ExceptionType type;


    public ApplicationException(String code, ExceptionType type) {
        super(code);
        this.type = type;
    }

    public ApplicationException(String code, List<? extends RuntimeException> errors, ExceptionType type) {
        super(code);
        this.errors.addAll(errors);
    }

    public ApplicationException(String code, List<? extends RuntimeException> errors, String value, ExceptionType type) {
        super(code);
        this.errors.addAll(errors);
        this.value = value;
    }

}
