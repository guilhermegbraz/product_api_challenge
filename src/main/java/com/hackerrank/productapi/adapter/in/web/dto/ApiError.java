package com.hackerrank.productapi.adapter.in.web.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.util.List;
import java.util.Map;

/**
 * Standardized API error response based on RFC 7807 (Problem Details for HTTP APIs)
 */
@Builder
@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiError {

    private final Instant timestamp;
    private final int status;
    private final String error;
    private final List<String> messages;
    private final String path;
    private final String type;
    private final String instance;
    private final Map<String, String> fieldErrors;
    private final List<String> details;
}