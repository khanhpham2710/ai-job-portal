package com.khanh.job.job_portal_api_gateway.service.impl;

import com.khanh.job.job_portal_api_gateway.config.RateLimiterProperties;
import com.khanh.job.job_portal_api_gateway.dto.RateLimitResult;
import com.khanh.job.job_portal_api_gateway.service.RateLimiterService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.context.annotation.Primary;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Primary
public class LuaScriptService implements RateLimiterService {

    private static final String KEY_PREFIX = "lua_script:";

    private final StringRedisTemplate redis;
    private final DefaultRedisScript<List> tokenBucketScript;
    private final RateLimiterProperties properties;

    @Override
    public @NonNull RateLimitResult check(@NonNull String clientId) {
        return execute(clientId, 1);
    }

    @Override
    public long getCapacity(@NonNull String clientId) {
        return properties.getCapacity();
    }

    @Override
    public long getAvailableTokens(@NonNull String clientId) {
        return execute(clientId, 0).remaining();
    }

    private RateLimitResult execute(String clientId, int consume) {
        List<?> result = redis.execute(
                tokenBucketScript,
                List.of(KEY_PREFIX + clientId),
                String.valueOf(properties.getCapacity()),
                String.valueOf(properties.getRefillRate()),
                String.valueOf(System.currentTimeMillis()),
                String.valueOf(consume));

        if (result.size() < 3) {
            throw new IllegalStateException("Invalid response from Redis Token Bucket script");
        }

        long allowed = toLong(result.get(0));
        long limit = toLong(result.get(1));
        long remaining = toLong(result.get(2));

        return new RateLimitResult(allowed == 1, limit, remaining);
    }

    private long toLong(Object value) {
        if (value instanceof Number number) {
            return number.longValue();
        }

        return Long.parseLong(value.toString());
    }
}
