package com.grioteproject.platform.shared.dto;

import com.grioteproject.platform.shared.paging.Paged;

import java.util.List;
import java.util.function.Function;

/**
 * A page of results, carrying only what a client needs to draw a pager.
 *
 * Spring's own Page serialises its sort, its pageable and its internals — a contract nobody
 * meant to publish, and one that changes between versions.
 */
public record PageResponse<T>(
        List<T> content,
        int page,
        int size,
        long totalElements,
        int totalPages) {

    public static <E, T> PageResponse<T> of(Paged<E> page, Function<E, T> mapper) {
        return new PageResponse<>(
                page.items().stream().map(mapper).toList(),
                page.page(),
                page.size(),
                page.total(),
                page.totalPages());
    }
}
