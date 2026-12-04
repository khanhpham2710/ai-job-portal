package com.khanh.job.common;

import com.khanh.job.dto.response.ApiResponse;
import org.jspecify.annotations.Nullable;
import org.springframework.http.HttpStatus;

public abstract class BaseController {
    protected <T> ApiResponse<T> createSuccessResponse(@Nullable T data, @Nullable HttpStatus status) {
        HttpStatus responseStatus = status != null ? status : HttpStatus.OK;

        return ApiResponse.build(data, responseStatus);
    }

    protected <T> ApiResponse<T> createSuccessResponse(@Nullable T data) {
        return createSuccessResponse(data, HttpStatus.OK);
    }
}
