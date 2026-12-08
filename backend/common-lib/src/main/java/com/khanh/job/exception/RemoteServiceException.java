package com.khanh.job.exception;

import lombok.Getter;
import org.jspecify.annotations.Nullable;
import org.springframework.http.HttpStatusCode;

@Getter
public class RemoteServiceException extends RuntimeException {

    private final HttpStatusCode status;
    private final @Nullable Object body;

    public RemoteServiceException(HttpStatusCode status, @Nullable Object body) {
        super("Remote service returned " + status.value());
        this.status = status;
        this.body = body;
    }
}
