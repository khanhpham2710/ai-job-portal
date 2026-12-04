package com.khanh.job.dto.response;

import org.jspecify.annotations.Nullable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

public class ApiResponse<T> extends ResponseEntity<BaseResponse<T>> {

    public ApiResponse(BaseResponse<T> body, HttpStatus status) {
        super(body, status);
    }

    public static <T> ApiResponse<T> build(@Nullable T data, HttpStatus status) {
        return new ApiResponse<>(BaseResponse.success(data), status);
    }
}
