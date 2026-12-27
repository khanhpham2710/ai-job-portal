package com.khanh.job.utils.service;

import java.time.Duration;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@ConditionalOnBean(RedisService.class)
@Slf4j
public class SessionService {
    private static final String PREFIX = "auth:revoked-session:";

    private final RedisService redisService;
    private final boolean failClosed = false;

    public void revoke(UUID sessionId, Duration ttl) {
        try {
            redisService.setStringWithTTL(PREFIX + sessionId, "1", ttl);
        } catch (Exception ex) {
            log.error("Failed to denylist revoked session {}", sessionId, ex);
        }
    }

    public boolean isRevoked(UUID sessionId) {
        try {
            return Boolean.TRUE.equals(redisService.hasKey(PREFIX + sessionId));
        } catch (Exception ex) {
            log.warn("Redis unavailable when checking session {} (failClosed={})", sessionId, failClosed, ex);
            return failClosed;
        }
    }
}
