package com.khanh.job.job_portal_api_gateway.config;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

@Data
@Validated
@Component
@ConfigurationProperties(prefix = "rate-limiter")
public class RateLimiterProperties {

    @Positive(message = "rate-limiter.capacity must be greater than 0") private long capacity = 10;

    @Positive(message = "rate-limiter.refill-rate must be greater than 0") private long refillRate = 5;

    @Min(value = 1000, message = "rate-limiter.timeout must be at least 1000 (ms)")
    private Integer timeout = 5000;
}
