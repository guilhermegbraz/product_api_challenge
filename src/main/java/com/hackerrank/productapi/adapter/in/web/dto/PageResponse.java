package com.hackerrank.productapi.adapter.in.web.dto;

import com.hackerrank.productapi.application.port.in.model.PaginatedResponse;

import java.util.List;

public record PageResponse<T>(
        List<T> content,
        int page,
        int size,
        long totalCount,
        int totalPages
) {
    public static <T> PageResponse<T> from(PaginatedResponse<T> result) {
        int totalPages = (int) Math.ceil((double) result.totalCount() / result.limit());
        return new PageResponse<>(
                result.data(),
                result.page(),
                result.size(),
                result.totalCount(),
                totalPages
        );
    }
}
