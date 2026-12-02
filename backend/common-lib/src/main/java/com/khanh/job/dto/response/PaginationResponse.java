package com.khanh.job.dto.response;

import java.util.List;

public record PaginationResponse<T>(
        List<T> data,
        int page,
        int pageSize,
        int totalPage,
        long totalCount
) {
    public static <T> PaginationResponse<T> pagination(
            List<T> data,
            int page,
            int pageSize,
            long count
    ) {
        if (page < 1) {
            throw new IllegalArgumentException("Page must be greater than 0");
        }

        if (pageSize < 1) {
            throw new IllegalArgumentException("Page size must be greater than 0");
        }

        int totalPage = (int) ((count + pageSize - 1L) / pageSize);

        return new PaginationResponse<>(data, page, pageSize, totalPage, count);
    }
}