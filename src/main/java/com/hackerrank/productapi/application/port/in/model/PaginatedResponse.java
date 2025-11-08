package com.hackerrank.productapi.application.port.in.model;

import lombok.Builder;

import java.util.List;

@Builder
public record PaginatedResponse<T>(
        List<T> data,
        int page,
        int size,
        int limit,
        long totalCount
) {}
