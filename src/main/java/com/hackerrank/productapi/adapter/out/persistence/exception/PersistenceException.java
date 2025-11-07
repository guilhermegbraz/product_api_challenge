package com.hackerrank.productapi.adapter.out.persistence.exception;

public class PersistenceException extends RuntimeException{

    public PersistenceException(String code) {
        super(code);
    }
}
