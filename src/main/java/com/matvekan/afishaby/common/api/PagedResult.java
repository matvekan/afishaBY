package com.matvekan.afishaby.common.api;

import java.util.List;

public record PagedResult<T>(
    List<T> items,
    int page,
    int size,
    long totalItems,
    int totalPages
) {
}
