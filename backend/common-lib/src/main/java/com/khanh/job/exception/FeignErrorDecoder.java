package com.khanh.job.exception;

import feign.Response;
import feign.codec.ErrorDecoder;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import org.springframework.http.HttpStatusCode;
import tools.jackson.databind.ObjectMapper;

public class FeignErrorDecoder implements ErrorDecoder {

    private final ObjectMapper objectMapper;

    public FeignErrorDecoder(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public Exception decode(String methodKey, Response response) {
        Object body = null;

        try {
            if (response.body() != null) {
                String responseBody =
                        new String(response.body().asInputStream().readAllBytes(), StandardCharsets.UTF_8);

                ErrorResponse<Object> errorResponse = objectMapper.readValue(
                        responseBody,
                        objectMapper.getTypeFactory().constructParametricType(ErrorResponse.class, Object.class));

                body = errorResponse.message();
            }
        } catch (IOException ignored) {
            // Keep body null if parsing fails
        }

        return new RemoteServiceException(HttpStatusCode.valueOf(response.status()), body);
    }
}
