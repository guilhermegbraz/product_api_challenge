package com.hackerrank.productapi.application.port.in.exception;

public interface ApplicationExceptionCode {
    String PERSISTENCE_ERROR = "PERSISTENCE_ERROR";
    String LIST_PRODUCTS_ERROR = "LIST_PRODUCTS_ERROR";
    String PRODUCT_NOT_FOUND = "PRODUCT_NOT_FOUND";
    String UNABLE_TO_SEARCH_PRODUCT = "UNABLE_TO_SEARCH_PRODUCT";
}
