package com.khanh.job.job_portal_api_gateway.config;

import jakarta.validation.constraints.Positive;
import java.util.List;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

@Data
@Validated
@Component
@ConfigurationProperties(prefix = "rate-limiter")
public class RateLimiterProperties {

    @Positive(message = "rate-limiter.capacity must be greater than 0") private long capacity = 10;

    /** Refill rate in tokens/second — 5 means ~5 requests per 1 second. */
    @Positive(message = "rate-limiter.refill-rate must be greater than 0") private long refillRate = 5;

    public long calculateRetryAfter() {
        return (long) Math.ceil(1000.0 / refillRate);
    }

    @Bean
    public DefaultRedisScript<List> tokenBucketScript() {
        DefaultRedisScript<List> script = new DefaultRedisScript<>();

        script.setLocation(new ClassPathResource("scripts/token_bucket.lua"));
        script.setResultType(List.class);

        return script;
    }
}
