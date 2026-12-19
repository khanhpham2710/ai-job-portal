package com.khanh.job.job_portal_api_gateway.service;

import com.khanh.job.job_portal_api_gateway.dto.RateLimitResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class RateLimiterService {

    private final RedisTokenBucketService redisTokenBucketService;

    public RateLimitResult check(String clientId) {
        try {
            return redisTokenBucketService.tryConsume(clientId);
        } catch (Exception e) {
            log.warn("Rate limiter unavailable, allowing request for {}: {}", clientId, e.toString());
            return RateLimitResult.unlimited(redisTokenBucketService.getCapacity(clientId));
        }
    }

    public long getCapacity(String clientId) {
        return redisTokenBucketService.getCapacity(clientId);
    }

    public long getAvailableTokens(String clientId) {
        return redisTokenBucketService.getAvailableTokens(clientId);
    }
}
