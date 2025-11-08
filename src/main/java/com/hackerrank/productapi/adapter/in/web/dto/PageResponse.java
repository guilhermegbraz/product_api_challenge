package com.hackerrank.productapi.adapter.in.web.dto;

import com.hackerrank.productapi.application.port.in.model.PaginatedResponse;

import java.util.List;
import java.util.function.Function;

public record PageResponse<D>(
        List<D> content,
        int page,
        int size,
        long totalCount,
        int totalPages
) {
    public static <T, D> PageResponse<D> from(PaginatedResponse<T> result, Function<T, D> mapper) {
        int totalPages = (int) Math.ceil((double) result.totalCount() / result.limit());
        return new PageResponse<>(
                result.data().stream().map(mapper).toList(),
                result.page(),
                result.size(),
                result.totalCount(),
                totalPages
        );
    }
}
