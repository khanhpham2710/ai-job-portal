package com.khanh.job.job_portal_api_gateway.service;

import com.khanh.job.job_portal_api_gateway.config.RateLimiterProperties;
import com.khanh.job.job_portal_api_gateway.dto.RateLimitResult;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

/**
 * Lưu trạng thái token bucket trong Redis (dùng StringRedisTemplate / Lettuce, không dùng Jedis).
 *
 * <p>Key:
 * <pre>
 * rate_limiter:tokens:{clientId}       -> số token hiện tại
 * rate_limiter:last_refill:{clientId}  -> thời điểm nạp token gần nhất (ms)
 * </pre>
 *
 */
@Service
@RequiredArgsConstructor
public class RedisTokenBucketService {

    private static final String TOKENS_KEY_PREFIX = "rate_limiter:tokens:";
    private static final String LAST_REFILL_KEY_PREFIX = "rate_limiter:last_refill:";

    private final StringRedisTemplate redisTemplate;
    private final RateLimiterProperties properties;

    public boolean isAllowed(String clientId) {
        return tryConsume(clientId).allowed();
    }

    public RateLimitResult tryConsume(String clientId) {
        String tokenKey = TOKENS_KEY_PREFIX + clientId;
        long capacity = properties.getCapacity();

        refillTokens(clientId);

        String tokenStr = redisTemplate.opsForValue().get(tokenKey);
        long currentTokens = tokenStr != null ? Long.parseLong(tokenStr) : capacity;

        if (currentTokens <= 0) {
            return new RateLimitResult(false, capacity, 0);
        }

        Long decremented = redisTemplate.opsForValue().decrement(tokenKey);
        if (decremented == null || decremented < 0) {
            return new RateLimitResult(false, capacity, 0);
        }
        return new RateLimitResult(true, capacity, decremented);
    }

    public long getCapacity(String clientId) {
        return properties.getCapacity();
    }

    public long getAvailableTokens(String clientId) {
        String tokenKey = TOKENS_KEY_PREFIX + clientId;

        refillTokens(clientId);

        String tokenStr = redisTemplate.opsForValue().get(tokenKey);
        return tokenStr != null ? Long.parseLong(tokenStr) : properties.getCapacity();
    }

    public void refillTokens(String clientId) {
        String tokensKey = TOKENS_KEY_PREFIX + clientId;
        String lastRefillKey = LAST_REFILL_KEY_PREFIX + clientId;

        long capacity = properties.getCapacity();
        long now = System.currentTimeMillis();

        String lastRefillStr = redisTemplate.opsForValue().get(lastRefillKey);
        if (lastRefillStr == null) {
            redisTemplate.opsForValue().set(tokensKey, String.valueOf(capacity));
            redisTemplate.opsForValue().set(lastRefillKey, String.valueOf(now));
            return;
        }

        long lastRefillTime = Long.parseLong(lastRefillStr);
        long elapsedTime = now - lastRefillTime;
        if (elapsedTime <= 0) {
            return;
        }

        long tokensToAdd = (elapsedTime * properties.getRefillRate()) / 1000;
        if (tokensToAdd < 0) {
            return;
        }

        String tokenStr = redisTemplate.opsForValue().get(tokensKey);
        long currentTokens = tokenStr != null ? Long.parseLong(tokenStr) : capacity;
        long newTokens = Math.min(capacity, currentTokens + tokensToAdd);

        redisTemplate.opsForValue().set(tokensKey, String.valueOf(newTokens));
        redisTemplate.opsForValue().set(lastRefillKey, String.valueOf(now));
    }
}
