package com.hackerrank.productapi.adapter.in.web.advice;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static com.hackerrank.productapi.adapter.out.persistence.exception.PersistenceExceptionCode.*;
import static com.hackerrank.productapi.application.port.in.exception.ApplicationExceptionCode.LIST_PRODUCTS_ERROR;
import static com.hackerrank.productapi.application.port.in.exception.ApplicationExceptionCode.PERSISTENCE_ERROR;
import static com.hackerrank.productapi.domain.exception.DomainExceptionCode.*;

public class ErrorCodeMessage {
    static final Map<String, String> USER_FRIENDLY_MESSAGES;
    static final Map<String, String> TITLES;

    static {
        Map<String, String> messages = new HashMap<>();

        // Validation Errors
        messages.put(INVALID_PRICE_FORMAT, "Price must be a valid number (e.g., 19.99).");
        messages.put(INVALID_RATING_FORMAT, "Rating must be a valid number between 0.0 and 5.0.");
        messages.put(PRODUCT_PRICE_NEGATIVE_ERROR, "Price cannot be negative.");
        messages.put(PRODUCT_RATING_NEGATIVE_ERROR, "Rating cannot be negative.");
        messages.put(PRODUCT_RATING_LIMIT, "Rating must be between 0.0 and 5.0.");
        messages.put(PRODUCT_RATING_REQUIRED, "Some required fields are missing. Please fill in all mandatory fields.");

        Map<String, String> titles = new HashMap<>();
        titles.put(PRODUCT_ALREADY_EXISTS, "A product with this name or ID already exists.");
        titles.put(PRODUCT_NOT_FOUND, "The product you are looking for could not be found.");
        titles.put(CANNOT_UPDATE_NONEXISTENT_PRODUCT, "Cannot update a product that doesn’t exist.");
        titles.put(CANNOT_DELETE_NONEXISTENT_PRODUCT, "Cannot delete a product that doesn’t exist.");
        titles.put(PRODUCT_CREATION_ERROR, "Error while creating product");
        titles.put(LIST_PRODUCTS_ERROR, "Error while Paginating products");
        titles.put(PERSISTENCE_ERROR, "Unable to persist product");

        // Infrastructure / Parsing
        messages.put(ERROR_READING_CSV, "An error occurred while reading our data base");
        messages.put(ERROR_WRITING_CSV, "An error occurred while writing on our data base");
        messages.put(ERROR_CREATING_CSV, "An error occurred while creating our data base");


        USER_FRIENDLY_MESSAGES = Collections.unmodifiableMap(messages);
        TITLES = Collections.unmodifiableMap(titles);
        }

}
