package com.trustlens.risk.application.dto;

import java.util.List;

public record PageResponse<T>(
    List<T> content,
    int page,
    int size,
    long totalElements,
    long totalPages
) {

    public static <T> PageResponse<T> of(
        List<T> content,
        int page,
        int size,
        long totalElements
    ) {

        long totalPages = totalElements / size
            + (totalElements % size == 0 ? 0 : 1);

        return new PageResponse<>(
            content,
            page,
            size,
            totalElements,
            totalPages
        );
    }
}
