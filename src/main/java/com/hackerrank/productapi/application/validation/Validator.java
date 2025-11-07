package com.hackerrank.productapi.application.validation;

import com.hackerrank.productapi.application.port.in.exception.ApplicationException;

public interface Validator<T> {
    ApplicationException checkViolations(T target);
}