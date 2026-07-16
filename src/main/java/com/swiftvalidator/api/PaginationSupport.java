package com.swiftvalidator.api;

import com.swiftvalidator.api.dto.PageResponse;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;

final class PaginationSupport {

    private PaginationSupport() {
    }

    static <T> PageResponse<T> page(List<T> items, int page, int size, String sort, Function<T, String> sortKey) {
        int normalizedPage = Math.max(page, 0);
        int normalizedSize = Math.max(size, 1);
        List<T> sorted = items.stream()
                .sorted(comparator(sort, sortKey))
                .toList();
        int from = Math.min(normalizedPage * normalizedSize, sorted.size());
        int to = Math.min(from + normalizedSize, sorted.size());
        int totalPages = (int) Math.ceil(sorted.size() / (double) normalizedSize);
        return new PageResponse<>(sorted.subList(from, to), normalizedPage, normalizedSize, sorted.size(), totalPages, sort);
    }

    private static <T> Comparator<T> comparator(String sort, Function<T, String> sortKey) {
        Comparator<T> comparator = Comparator.comparing(item -> nullSafe(sortKey.apply(item)), String.CASE_INSENSITIVE_ORDER);
        return sort != null && sort.toLowerCase(Locale.ROOT).endsWith(",desc") ? comparator.reversed() : comparator;
    }

    private static String nullSafe(String value) {
        return value == null ? "" : value;
    }
}
