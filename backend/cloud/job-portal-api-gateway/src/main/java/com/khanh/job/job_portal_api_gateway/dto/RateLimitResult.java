package com.khanh.job.job_portal_api_gateway.dto;

public record RateLimitResult(boolean allowed, long remaining, long retryAfterSeconds) {
    public static RateLimitResult unlimited(long limit) {
        return new RateLimitResult(true, limit, 0);
    }
}
