package com.openclaw.common.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Paginated result wrapper
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PageResult<T> {

    private List<T> records;
    private long total;
    private int page;
    private int pageSize;
    private int totalPages;

    /**
     * Create empty page result
     */
    public static <T> PageResult<T> empty() {
        return PageResult.<T>builder()
                .records(List.of())
                .total(0)
                .page(1)
                .pageSize(20)
                .totalPages(0)
                .build();
    }

    /**
     * Create page result with records
     */
    public static <T> PageResult<T> of(List<T> records, long total, int page, int pageSize) {
        int totalPages = (int) Math.ceil((double) total / pageSize);
        return PageResult.<T>builder()
                .records(records)
                .total(total)
                .page(page)
                .pageSize(pageSize)
                .totalPages(totalPages)
                .build();
    }
}
