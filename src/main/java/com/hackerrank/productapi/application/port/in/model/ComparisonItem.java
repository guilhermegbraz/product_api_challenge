package com.hackerrank.productapi.application.port.in.model;

import lombok.Builder;

import java.util.Map;

@Builder
public record ComparisonItem(
        String attribute,
        Map<String, String> values
) {}
