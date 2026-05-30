package com.rentalsolution.adapter.inbound.rest.dto.response;

import lombok.Builder;
import lombok.Value;

import java.util.List;

@Value
@Builder
public class PagedResponse<T> {
    List<T> data;
    long totalCount;
    int page;
    int pageSize;
    int totalPages;

    public static <T> PagedResponse<T> of(List<T> data, long totalCount, int page, int pageSize) {
        int totalPages = pageSize > 0 ? (int) Math.ceil((double) totalCount / pageSize) : 0;
        return PagedResponse.<T>builder()
                .data(data)
                .totalCount(totalCount)
                .page(page)
                .pageSize(pageSize)
                .totalPages(totalPages)
                .build();
    }
}
