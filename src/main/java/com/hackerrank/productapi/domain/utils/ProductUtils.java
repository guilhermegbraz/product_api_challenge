package com.hackerrank.productapi.domain.utils;

import com.hackerrank.productapi.application.port.in.exception.ApplicationException;
import com.hackerrank.productapi.application.port.in.exception.ExceptionType;
import com.hackerrank.productapi.domain.exception.DomainException;

import java.util.List;
import java.util.UUID;

import static com.hackerrank.productapi.application.port.in.exception.ApplicationExceptionCode.PRODUCT_NOT_FOUND;
import static com.hackerrank.productapi.application.port.in.exception.ApplicationExceptionCode.UNABLE_TO_SEARCH_PRODUCT;
import static com.hackerrank.productapi.domain.exception.DomainExceptionCode.PRODUCT_INVALID_ID_FORMAT;

public class ProductUtils {

    public static UUID parseProductId(String id) {
        try {
            return UUID.fromString(id);
        } catch (IllegalArgumentException e) {
            throw new DomainException(PRODUCT_INVALID_ID_FORMAT);
        }
    }
}
