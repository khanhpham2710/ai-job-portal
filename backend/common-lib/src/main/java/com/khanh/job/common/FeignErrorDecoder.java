package com.khanh.job.common;

import com.khanh.job.exception.RemoteServiceException;
import feign.Response;
import feign.codec.ErrorDecoder;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import org.springframework.http.HttpStatusCode;

public class FeignErrorDecoder implements ErrorDecoder {

    @Override
    public Exception decode(String methodKey, Response response) {
        String body = null;
        try {
            if (response.body() != null) {
                body = new String(response.body().asInputStream().readAllBytes(), StandardCharsets.UTF_8);
            }
        } catch (IOException ignored) {
            // không đọc được body thì thôi, vẫn giữ status
        }
        return new RemoteServiceException(HttpStatusCode.valueOf(response.status()), body);
    }
}
