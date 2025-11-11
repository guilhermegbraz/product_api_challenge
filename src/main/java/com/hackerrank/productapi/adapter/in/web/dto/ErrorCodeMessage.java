package com.hackerrank.productapi.adapter.in.web.dto;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static com.hackerrank.productapi.adapter.out.persistence.exception.PersistenceExceptionCode.*;
import static com.hackerrank.productapi.application.port.in.exception.ApplicationExceptionCode.*;
import static com.hackerrank.productapi.application.port.in.exception.ApplicationExceptionCode.PRODUCT_NOT_FOUND;
import static com.hackerrank.productapi.domain.exception.DomainExceptionCode.*;

public class ErrorCodeMessage {
    public static final Map<String, String> USER_FRIENDLY_MESSAGES;
    public static final Map<String, String> TITLES;

    static {
        Map<String, String> messages = new HashMap<>();

        // Validation Errors
        messages.put(INVALID_PRICE_FORMAT, "Price must be a valid number (e.g., 19.99).");
        messages.put(INVALID_RATING_FORMAT, "Rating must be a valid number between 0.0 and 5.0.");
        messages.put(PRODUCT_PRICE_NEGATIVE_ERROR, "Price cannot be negative.");
        messages.put(PRODUCT_RATING_NEGATIVE_ERROR, "Rating cannot be negative.");
        messages.put(PRODUCT_RATING_LIMIT, "Rating must be between 0.0 and 5.0.");
        messages.put(PRODUCT_RATING_REQUIRED, "Some required fields are missing. Please fill in all mandatory fields.");
        messages.put(PRODUCT_INVALID_ID_FORMAT, "Product ID must be a valid UUID.");
        messages.put(PRODUCT_NOT_FOUND, "Product with id %s not found");

        Map<String, String> titles = new HashMap<>();
        titles.put(PRODUCT_ALREADY_EXISTS, "A product with this name or ID already exists.");
        titles.put(CANNOT_UPDATE_NONEXISTENT_PRODUCT, "Cannot update a product that doesn’t exist.");
        titles.put(CANNOT_DELETE_NONEXISTENT_PRODUCT, "Cannot delete a product that doesn’t exist.");
        titles.put(PRODUCT_CREATION_ERROR, "Error while creating product");
        titles.put(LIST_PRODUCTS_ERROR, "Error while Paginating products");
        titles.put(PERSISTENCE_ERROR, "Unable to persist product");
        titles.put(UNABLE_TO_SEARCH_PRODUCT, "Unable to retrieve product");
        titles.put(PRODUCT_NOT_FOUND, "Product with id %s not found");
        titles.put(PRODUCT_PATCH_ERROR, "Unable to update product");
        titles.put(UNABLE_TO_DELETE_PRODUCT, "Unable to delete product");

        // Infrastructure / Parsing
        messages.put(ERROR_READING_CSV, "An error occurred while reading our data base");
        messages.put(ERROR_WRITING_CSV, "An error occurred while writing on our data base");
        messages.put(ERROR_CREATING_CSV, "An error occurred while creating our data base");


        USER_FRIENDLY_MESSAGES = Collections.unmodifiableMap(messages);
        TITLES = Collections.unmodifiableMap(titles);
        }

}
