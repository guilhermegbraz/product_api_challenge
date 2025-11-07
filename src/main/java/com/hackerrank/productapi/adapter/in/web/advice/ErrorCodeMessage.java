package com.hackerrank.productapi.adapter.in.web.advice;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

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
        // Infrastructure / Parsing
        messages.put("CSV_READ_ERROR", "An error occurred while reading the CSV file.");
        messages.put("CSV_WRITE_ERROR", "An error occurred while writing to the CSV file.");
        messages.put("CSV_PARSE_ERROR", "Some product data could not be parsed correctly.");
        messages.put("CSV_DUPLICATE_ENTRY", "This record already exists in the CSV data store.");

        // Generic Domain Errors
        messages.put("UNKNOWN_ERROR", "An unexpected error occurred. Please try again later.");

        USER_FRIENDLY_MESSAGES = Collections.unmodifiableMap(messages);
        TITLES = Collections.unmodifiableMap(titles);
        }

}
