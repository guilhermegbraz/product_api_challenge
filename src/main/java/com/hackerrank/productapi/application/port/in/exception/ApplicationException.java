package com.hackerrank.productapi.application.port.in.exception;

import lombok.Getter;

import java.util.ArrayList;
import java.util.List;

@Getter
public class ApplicationException extends RuntimeException{
    List<? extends RuntimeException> errors;
    String value;
    ExceptionType type;


    public ApplicationException(String code, ExceptionType type) {
        super(code);
        this.type = type;
    }

    public ApplicationException(String code, List<? extends RuntimeException> errors, ExceptionType type) {
        super(code);
        this.errors = errors;
        this.type = type;
    }

    public ApplicationException(String code, String value, List<? extends RuntimeException> errors, ExceptionType type) {
        super(code);
        this.errors = errors;
        this.type = type;
        this.value = value;
    }

    public ApplicationException(String code, String value, ExceptionType type) {
        super(code);
        this.value = value;
        this.type = type;
    }

}
