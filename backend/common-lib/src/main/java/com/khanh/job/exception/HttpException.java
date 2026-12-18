package com.khanh.job.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class HttpException extends RuntimeException {
    private final HttpStatus status;

    public HttpException(HttpStatus httpStatus, String message) {
        this.status = httpStatus;
        super(message);
    }
}
