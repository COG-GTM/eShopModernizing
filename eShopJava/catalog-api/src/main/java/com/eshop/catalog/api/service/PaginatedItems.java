package com.eshop.catalog.api.service;

import java.util.List;

/** Same JSON shape as eShopCoreAPI's PaginatedItemsViewModel: {pageIndex, pageSize, count, data}. */
public record PaginatedItems<T>(int pageIndex, int pageSize, long count, List<T> data) {
}
