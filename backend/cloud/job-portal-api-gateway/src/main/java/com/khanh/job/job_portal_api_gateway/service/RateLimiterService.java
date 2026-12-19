package com.khanh.job.job_portal_api_gateway.service;

import com.khanh.job.job_portal_api_gateway.dto.RateLimitResult;

public interface RateLimiterService {

    RateLimitResult check(String clientId);

    long getCapacity(String clientId);

    long getAvailableTokens(String clientId);
}
