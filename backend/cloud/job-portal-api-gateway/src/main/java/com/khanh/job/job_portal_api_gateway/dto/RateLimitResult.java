package com.khanh.job.job_portal_api_gateway.dto;

public record RateLimitResult(boolean allowed, long limit, long remaining) {
    public static RateLimitResult unlimited(long limit) {
        return new RateLimitResult(true, limit, limit);
    }
}
