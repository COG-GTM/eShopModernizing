package com.eshop.catalog.web.model;

import java.util.List;

public record PaginatedItems<T>(int actualPage, int itemsPerPage, long totalItems, int totalPages, List<T> data) {

    public static <T> PaginatedItems<T> of(int pageIndex, int pageSize, long totalItems, List<T> data) {
        int totalPages = pageSize <= 0 ? 0 : (int) Math.ceil((double) totalItems / pageSize);
        return new PaginatedItems<>(pageIndex, pageSize, totalItems, totalPages, data);
    }
}
